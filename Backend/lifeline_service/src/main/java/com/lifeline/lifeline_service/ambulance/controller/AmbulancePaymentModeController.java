package com.lifeline.lifeline_service.ambulance.controller;

import com.lifeline.lifeline_service.ambulance.dto.AmbulancePaymentModeRequest;
import com.lifeline.lifeline_service.ambulance.dto.AmbulancePaymentModeResponse;
import com.lifeline.lifeline_service.ambulance.service.AmbulancePaymentModeService;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ambulance-payment-modes")
@RequiredArgsConstructor
public class AmbulancePaymentModeController {

    private final AmbulancePaymentModeService paymentModeService;

    // ============================================================
    // CREATE
    // ============================================================

    @PostMapping
    public ResponseEntity<AmbulancePaymentModeResponse> createPaymentMode(
            @Valid @RequestBody AmbulancePaymentModeRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        AmbulancePaymentModeResponse response = paymentModeService.create(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ============================================================
    // LIST
    // ============================================================

    @GetMapping
    public ResponseEntity<List<AmbulancePaymentModeResponse>> listPaymentModes() {
        Long userId = SecurityUtils.currentUserId();
        List<AmbulancePaymentModeResponse> response = paymentModeService.list(userId);
        return ResponseEntity.ok(response);
    }

    // ============================================================
    // UPDATE
    // ============================================================

    @PutMapping("/{paymentModeId}")
    public ResponseEntity<AmbulancePaymentModeResponse> updatePaymentMode(
            @PathVariable Long paymentModeId,
            @Valid @RequestBody AmbulancePaymentModeRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        AmbulancePaymentModeResponse response = paymentModeService.update(userId, paymentModeId, request);
        return ResponseEntity.ok(response);
    }

    // ============================================================
    // DELETE
    // ============================================================

    @DeleteMapping("/{paymentModeId}")
    public ResponseEntity<Void> deletePaymentMode(
            @PathVariable Long paymentModeId
    ) {
        Long userId = SecurityUtils.currentUserId();
        paymentModeService.delete(userId, paymentModeId);
        return ResponseEntity.noContent().build();
    }
}
