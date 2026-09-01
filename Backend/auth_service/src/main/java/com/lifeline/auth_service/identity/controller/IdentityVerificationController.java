package com.lifeline.auth_service.identity.controller;

import com.lifeline.auth_service.identity.dto.IdentityVerificationRequest;
import com.lifeline.auth_service.identity.entity.UserIdentityVerification;
import com.lifeline.auth_service.identity.entity.VerificationStatus;
import com.lifeline.auth_service.identity.service.IdentityVerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/identity-verifications")
@RequiredArgsConstructor
public class IdentityVerificationController {

    private final IdentityVerificationService service;

    @PostMapping
    public ResponseEntity<UserIdentityVerification> submit(@Valid @RequestBody IdentityVerificationRequest request) {
        return ResponseEntity.ok(service.submit(request));
    }

    @PatchMapping("/{verificationId}/status")
    public ResponseEntity<UserIdentityVerification> updateStatus(@PathVariable Long verificationId,
                                                                   @RequestParam VerificationStatus status) {
        return ResponseEntity.ok(service.updateStatus(verificationId, status));
    }
}
