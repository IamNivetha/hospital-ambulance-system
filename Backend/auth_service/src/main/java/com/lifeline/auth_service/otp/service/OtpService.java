package com.lifeline.auth_service.otp.service;

import com.lifeline.auth_service.config.OtpConfig;
import com.lifeline.auth_service.exception.AuthenticationException;
import com.lifeline.auth_service.otp.dto.SendOtpRequest;
import com.lifeline.auth_service.otp.dto.VerifyOtpRequest;
import com.lifeline.auth_service.otp.entity.DeliveryChannel;
import com.lifeline.auth_service.otp.entity.DeliveryStatus;
import com.lifeline.auth_service.otp.entity.IdentifierType;
import com.lifeline.auth_service.otp.entity.OtpDeliveryLog;
import com.lifeline.auth_service.otp.entity.OtpStatus;
import com.lifeline.auth_service.otp.entity.OtpVerification;
import com.lifeline.auth_service.otp.repository.OtpDeliveryLogRepository;
import com.lifeline.auth_service.otp.repository.OtpVerificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpVerificationRepository otpRepository;
    private final OtpDeliveryLogRepository otpDeliveryLogRepository;
    private final OtpConfig otpConfig;
    @Autowired(required = false)
    private JavaMailSender mailSender;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();

    public void sendOtp(SendOtpRequest request) {
        String otp = generateNumericOtp(otpConfig.getLength());

        IdentifierType identifierType = request.getIdentifierType() != null 
                ? request.getIdentifierType() : IdentifierType.EMAIL;

        // Force EMAIL channel delivery for all patient/driver/user OTP requests
        identifierType = IdentifierType.EMAIL;

        OtpVerification verification = OtpVerification.builder()
                .identifier(request.getIdentifier())
                .identifierType(identifierType)
                .purpose(request.getPurpose())
                .otpHash(passwordEncoder.encode(otp))
                .expiresAt(LocalDateTime.now().plusMinutes(otpConfig.getExpiryMinutes()))
                .attempts((byte) 0)
                .maxAttempts((byte) otpConfig.getMaxAttempts())
                .status(OtpStatus.PENDING)
                .build();

        OtpVerification saved = otpRepository.save(verification);
        sendViaProvider(saved, otp);
    }

    public boolean verifyOtp(VerifyOtpRequest request) {
        OtpVerification verification = otpRepository
                .findTopByIdentifierAndPurposeAndStatusOrderByCreatedAtDesc(
                        request.getIdentifier(), request.getPurpose(), OtpStatus.PENDING)
                .orElseThrow(() -> new AuthenticationException("No pending OTP found for this identifier"));

        if (verification.getExpiresAt().isBefore(LocalDateTime.now())) {
            verification.setStatus(OtpStatus.EXPIRED);
            otpRepository.save(verification);
            throw new AuthenticationException("OTP has expired");
        }

        if (verification.getAttempts() >= verification.getMaxAttempts()) {
            verification.setStatus(OtpStatus.FAILED);
            otpRepository.save(verification);
            throw new AuthenticationException("Maximum OTP attempts exceeded");
        }

        boolean matches = passwordEncoder.matches(request.getOtp(), verification.getOtpHash());

        if (!matches) {
            verification.setAttempts((byte) (verification.getAttempts() + 1));
            otpRepository.save(verification);
            throw new AuthenticationException("Invalid OTP");
        }

        verification.setStatus(OtpStatus.VERIFIED);
        verification.setVerifiedAt(LocalDateTime.now());
        otpRepository.save(verification);
        return true;
    }

    private String generateNumericOtp(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private void sendViaProvider(OtpVerification verification, String otp) {
        log.info("Email OTP [{}] generated for {} (Purpose: {})",
                otp, verification.getIdentifier(), verification.getPurpose());

        DeliveryStatus deliveryStatus = DeliveryStatus.DELIVERED;
        String errorMessage = null;
        String provider = "stub";

        try {
            if (mailSender != null) {
                provider = "smtp";
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(verification.getIdentifier());
                message.setSubject("LIFELINE - Verification OTP Code: " + otp);
                message.setText(String.format(
                        "Hello,\n\n" +
                        "Your LIFELINE verification code for %s is:\n\n" +
                        "%s\n\n" +
                        "This code is valid for %d minutes.\n\n" +
                        "If you did not request this code, please ignore this email.\n\n" +
                        "Thank you,\n" +
                        "LIFELINE Team",
                        verification.getPurpose(),
                        otp,
                        otpConfig.getExpiryMinutes()
                ));
                mailSender.send(message);
                log.info("OTP email successfully dispatched to {}", verification.getIdentifier());
            }
        } catch (Exception e) {
            log.error("Failed to send OTP email to {}: {}", verification.getIdentifier(), e.getMessage());
            deliveryStatus = DeliveryStatus.FAILED;
            errorMessage = e.getMessage();
        }

        OtpDeliveryLog deliveryLog = OtpDeliveryLog.builder()
                .otpId(verification.getOtpId())
                .channel(DeliveryChannel.EMAIL)
                .provider(provider)
                .deliveryStatus(deliveryStatus)
                .failureReason(errorMessage)
                .build();

        otpDeliveryLogRepository.save(deliveryLog);
    }
}
