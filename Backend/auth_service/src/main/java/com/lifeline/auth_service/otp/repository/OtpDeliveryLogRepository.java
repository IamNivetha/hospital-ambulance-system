package com.lifeline.auth_service.otp.repository;

import com.lifeline.auth_service.otp.entity.OtpDeliveryLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OtpDeliveryLogRepository extends JpaRepository<OtpDeliveryLog, Long> {
    List<OtpDeliveryLog> findByOtpIdOrderByCreatedAtDesc(Long otpId);
}
