package com.lifeline.lifeline_service.payment.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.payment.dto.SettlementRequest;
import com.lifeline.lifeline_service.payment.dto.SettlementResponse;
import com.lifeline.lifeline_service.payment.service.SettlementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementService settlementService;

    @PostMapping("/api/settlements")
    public ResponseEntity<List<SettlementResponse>> createSettlements(
            @Valid @RequestBody SettlementRequest request
    ) {
        Long hospitalUserId = SecurityUtils.currentUserId();
        List<SettlementResponse> response = settlementService.createSettlements(hospitalUserId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/organizations/me/settlements")
    public ResponseEntity<List<SettlementResponse>> getMySettlements() {
        Long userId = SecurityUtils.currentUserId();
        List<SettlementResponse> response = settlementService.getOrganizationSettlements(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/admin/settlements")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<SettlementResponse>> getAllSettlements() {
        return ResponseEntity.ok(settlementService.getSettlementsForAdmin());
    }

    @PutMapping("/api/admin/settlements/{settlementId}/verify")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<SettlementResponse> verifySettlement(
            @PathVariable String settlementId,
            @RequestParam boolean verify
    ) {
        Long adminUserId = SecurityUtils.currentUserId();
        SettlementResponse response = settlementService.verifySettlement(adminUserId, settlementId, verify);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/admin/settlements/{settlementId}/process")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<SettlementResponse> processSettlement(
            @PathVariable String settlementId
    ) {
        Long adminUserId = SecurityUtils.currentUserId();
        SettlementResponse response = settlementService.processSettlement(adminUserId, settlementId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/admin/settlements/{settlementId}/paid")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<SettlementResponse> markAsPaid(
            @PathVariable String settlementId,
            @RequestBody Map<String, String> body
    ) {
        Long adminUserId = SecurityUtils.currentUserId();
        String transferId = body.get("transferId");
        if (transferId == null || transferId.isBlank()) {
            throw new com.lifeline.lifeline_service.exception.BadRequestException("Transfer ID is required");
        }
        SettlementResponse response = settlementService.markAsPaid(adminUserId, settlementId, transferId);
        return ResponseEntity.ok(response);
    }
}
