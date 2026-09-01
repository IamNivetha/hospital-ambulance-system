package com.lifeline.lifeline_service.organization.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.organization.dto.OrganizationBankDetailRequest;
import com.lifeline.lifeline_service.organization.dto.OrganizationBankDetailResponse;
import com.lifeline.lifeline_service.organization.service.OrganizationBankDetailService;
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
public class OrganizationBankDetailController {

    private final OrganizationBankDetailService bankDetailService;

    @PostMapping("/api/organizations/me/bank-details")
    public ResponseEntity<OrganizationBankDetailResponse> addBankDetail(
            @Valid @RequestBody OrganizationBankDetailRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        OrganizationBankDetailResponse response = bankDetailService.addBankDetail(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/organizations/me/bank-details")
    public ResponseEntity<List<OrganizationBankDetailResponse>> getMyBankDetails() {
        Long userId = SecurityUtils.currentUserId();
        List<OrganizationBankDetailResponse> response = bankDetailService.getMyBankDetails(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/organizations/me/bank-details/{bankDetailId}")
    public ResponseEntity<OrganizationBankDetailResponse> updateBankDetail(
            @PathVariable String bankDetailId,
            @Valid @RequestBody OrganizationBankDetailRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        OrganizationBankDetailResponse response = bankDetailService.updateBankDetail(userId, bankDetailId, request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/organizations/me/bank-details/{bankDetailId}/make-primary")
    public ResponseEntity<OrganizationBankDetailResponse> makePrimary(
            @PathVariable String bankDetailId
    ) {
        Long userId = SecurityUtils.currentUserId();
        OrganizationBankDetailResponse response = bankDetailService.makePrimary(userId, bankDetailId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/admin/organizations/{organizationId}/bank-details")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<OrganizationBankDetailResponse>> getBankDetailsForAdmin(
            @PathVariable String organizationId
    ) {
        Long adminUserId = SecurityUtils.currentUserId();
        List<OrganizationBankDetailResponse> response = bankDetailService.getBankDetailsForAdmin(adminUserId, organizationId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/admin/organizations/bank-details/{bankDetailId}/verify")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<OrganizationBankDetailResponse> verifyBankDetail(
            @PathVariable String bankDetailId,
            @RequestParam String reference
    ) {
        Long adminUserId = SecurityUtils.currentUserId();
        OrganizationBankDetailResponse response = bankDetailService.verifyBankDetail(adminUserId, bankDetailId, true, reference, null);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/admin/organizations/bank-details/{bankDetailId}/reject")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<OrganizationBankDetailResponse> rejectBankDetail(
            @PathVariable String bankDetailId,
            @RequestBody Map<String, String> body
    ) {
        Long adminUserId = SecurityUtils.currentUserId();
        String reason = body.getOrDefault("rejectionReason", "Rejected by administrator");
        OrganizationBankDetailResponse response = bankDetailService.verifyBankDetail(adminUserId, bankDetailId, false, null, reason);
        return ResponseEntity.ok(response);
    }
}
