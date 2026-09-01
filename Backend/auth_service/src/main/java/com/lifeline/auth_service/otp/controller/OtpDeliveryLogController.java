package com.lifeline.auth_service.otp.controller;

import com.lifeline.auth_service.otp.entity.OtpDeliveryLog;
import com.lifeline.auth_service.otp.repository.OtpDeliveryLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read-only endpoint for inspecting OTP delivery attempts - useful for
 * testing and support/debugging ("did the SMS actually go out?").
 * Rows are only ever written internally by OtpService.
 *
 * Falls under /api/otp/** which is already public in SecurityConfig,
 * matching the existing send/verify endpoints.
 */
@RestController
@RequestMapping("/api/otp/delivery-logs")
@RequiredArgsConstructor
public class OtpDeliveryLogController {

    private final OtpDeliveryLogRepository otpDeliveryLogRepository;

    @GetMapping("/{otpId}")
    public ResponseEntity<List<OtpDeliveryLog>> getForOtp(@PathVariable Long otpId) {
        return ResponseEntity.ok(otpDeliveryLogRepository.findByOtpIdOrderByCreatedAtDesc(otpId));
    }
}
