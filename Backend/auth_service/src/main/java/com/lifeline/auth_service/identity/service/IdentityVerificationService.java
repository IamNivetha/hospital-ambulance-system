package com.lifeline.auth_service.identity.service;

import com.lifeline.auth_service.exception.ResourceNotFoundException;
import com.lifeline.auth_service.identity.dto.IdentityVerificationRequest;
import com.lifeline.auth_service.identity.entity.UserIdentityVerification;
import com.lifeline.auth_service.identity.entity.VerificationStatus;
import com.lifeline.auth_service.identity.repository.UserIdentityVerificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class IdentityVerificationService {

    private final UserIdentityVerificationRepository repository;

    public UserIdentityVerification submit(IdentityVerificationRequest request) {
        UserIdentityVerification verification = UserIdentityVerification.builder()
                .userId(request.getUserId())
                .identityType(request.getIdentityType())
                .identityHash(sha256(request.getIdentityNumber()))
                .verificationStatus(VerificationStatus.PENDING)
                .build();
        return repository.save(verification);
    }

    public UserIdentityVerification updateStatus(Long verificationId, VerificationStatus status) {
        UserIdentityVerification verification = repository.findById(verificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Verification not found: " + verificationId));
        verification.setVerificationStatus(status);
        if (status == VerificationStatus.VERIFIED) {
            verification.setVerifiedAt(LocalDateTime.now());
        }
        return repository.save(verification);
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes());
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
