package com.lifeline.lifeline_service.hospital.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.hospital.dto.HospitalAccreditationRequest;
import com.lifeline.lifeline_service.hospital.dto.HospitalAccreditationResponse;
import com.lifeline.lifeline_service.hospital.service.HospitalAccreditationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hospitals")
@RequiredArgsConstructor
public class HospitalAccreditationController {

    private final HospitalAccreditationService accreditationService;

    // ============================================================
    // CREATE (SECURE - /me)
    // ============================================================

    @PostMapping("/me/accreditations")
    public ResponseEntity<HospitalAccreditationResponse> createAccreditation(
            @Valid @RequestBody HospitalAccreditationRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        HospitalAccreditationResponse response = accreditationService.create(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ============================================================
    // LIST (PUBLIC LOOKUP - /{organizationId})
    // ============================================================

    @GetMapping("/{organizationId}/accreditations")
    public ResponseEntity<List<HospitalAccreditationResponse>> listAccreditations(
            @PathVariable String organizationId
    ) {
        List<HospitalAccreditationResponse> response = accreditationService.list(organizationId);
        return ResponseEntity.ok(response);
    }

    // ============================================================
    // UPDATE (SECURE - /me)
    // ============================================================

    @PutMapping("/me/accreditations/{accreditationId}")
    public ResponseEntity<HospitalAccreditationResponse> updateAccreditation(
            @PathVariable Long accreditationId,
            @Valid @RequestBody HospitalAccreditationRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        HospitalAccreditationResponse response = accreditationService.update(userId, accreditationId, request);
        return ResponseEntity.ok(response);
    }

    // ============================================================
    // DELETE (SECURE - /me)
    // ============================================================

    @DeleteMapping("/me/accreditations/{accreditationId}")
    public ResponseEntity<Void> deleteAccreditation(
            @PathVariable Long accreditationId
    ) {
        Long userId = SecurityUtils.currentUserId();
        accreditationService.delete(userId, accreditationId);
        return ResponseEntity.noContent().build();
    }
}
