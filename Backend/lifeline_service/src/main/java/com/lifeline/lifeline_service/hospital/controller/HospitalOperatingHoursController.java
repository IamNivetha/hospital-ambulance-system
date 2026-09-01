package com.lifeline.lifeline_service.hospital.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.hospital.dto.HospitalOperatingHoursRequest;
import com.lifeline.lifeline_service.hospital.dto.HospitalOperatingHoursResponse;
import com.lifeline.lifeline_service.hospital.service.HospitalOperatingHoursService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hospitals")
@RequiredArgsConstructor
public class HospitalOperatingHoursController {

    private final HospitalOperatingHoursService operatingHoursService;

    // ============================================================
    // CREATE (SECURE - /me)
    // ============================================================

    @PostMapping("/me/operating-hours")
    public ResponseEntity<HospitalOperatingHoursResponse> createOperatingHours(
            @Valid @RequestBody HospitalOperatingHoursRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        HospitalOperatingHoursResponse response = operatingHoursService.create(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ============================================================
    // LIST (PUBLIC LOOKUP - /{organizationId})
    // ============================================================

    @GetMapping("/{organizationId}/operating-hours")
    public ResponseEntity<List<HospitalOperatingHoursResponse>> listOperatingHours(
            @PathVariable String organizationId
    ) {
        List<HospitalOperatingHoursResponse> response = operatingHoursService.list(organizationId);
        return ResponseEntity.ok(response);
    }

    // ============================================================
    // UPDATE (SECURE - /me)
    // ============================================================

    @PutMapping("/me/operating-hours/{operatingHoursId}")
    public ResponseEntity<HospitalOperatingHoursResponse> updateOperatingHours(
            @PathVariable String operatingHoursId,
            @Valid @RequestBody HospitalOperatingHoursRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        HospitalOperatingHoursResponse response = operatingHoursService.update(userId, operatingHoursId, request);
        return ResponseEntity.ok(response);
    }

    // ============================================================
    // DELETE (SECURE - /me)
    // ============================================================

    @DeleteMapping("/me/operating-hours/{operatingHoursId}")
    public ResponseEntity<Void> deleteOperatingHours(
            @PathVariable String operatingHoursId
    ) {
        Long userId = SecurityUtils.currentUserId();
        operatingHoursService.delete(userId, operatingHoursId);
        return ResponseEntity.noContent().build();
    }
}