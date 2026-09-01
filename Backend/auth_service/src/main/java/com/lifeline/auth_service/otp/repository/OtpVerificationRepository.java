package com.lifeline.auth_service.otp.repository;

import com.lifeline.auth_service.otp.entity.OtpPurpose;
import com.lifeline.auth_service.otp.entity.OtpStatus;
import com.lifeline.auth_service.otp.entity.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {
    Optional<OtpVerification> findTopByIdentifierAndPurposeAndStatusOrderByCreatedAtDesc(
            String identifier, OtpPurpose purpose, OtpStatus status);
}
