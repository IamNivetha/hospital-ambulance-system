package com.lifeline.lifeline_service.ambulance.controller;

import com.lifeline.lifeline_service.ambulance.dto.*;
import com.lifeline.lifeline_service.ambulance.enums.AmbulanceStatus;
import com.lifeline.lifeline_service.ambulance.enums.AmbulanceType;
import com.lifeline.lifeline_service.ambulance.service.AmbulanceService;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ambulances")
@RequiredArgsConstructor
public class AmbulanceController {

    private final AmbulanceService ambulanceService;

    // ============================================================
    // CREATE
    // ============================================================

    @PostMapping
    public ResponseEntity<AmbulanceResponse> createAmbulance(
            @Valid @RequestBody AmbulanceRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        AmbulanceResponse response = ambulanceService.create(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ============================================================
    // READ (SINGLE)
    // ============================================================

    @GetMapping("/{ambulanceId}")
    public ResponseEntity<AmbulanceResponse> getAmbulance(
            @PathVariable String ambulanceId
    ) {
        Long userId = SecurityUtils.currentUserId();
        AmbulanceResponse response = ambulanceService.get(userId, ambulanceId);
        return ResponseEntity.ok(response);
    }

    // ============================================================
    // LIST (WITH FILTERING)
    // ============================================================

    @GetMapping
    public ResponseEntity<List<AmbulanceResponse>> listAmbulances(
            @RequestParam(value = "status", required = false) AmbulanceStatus status,
            @RequestParam(value = "ambulanceType", required = false) AmbulanceType ambulanceType
    ) {
        Long userId = SecurityUtils.currentUserId();
        List<AmbulanceResponse> response = ambulanceService.list(userId, status, ambulanceType);
        return ResponseEntity.ok(response);
    }

    // ============================================================
    // UPDATE
    // ============================================================

    @PutMapping("/{ambulanceId}")
    public ResponseEntity<AmbulanceResponse> updateAmbulance(
            @PathVariable String ambulanceId,
            @Valid @RequestBody AmbulanceRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        AmbulanceResponse response = ambulanceService.update(userId, ambulanceId, request);
        return ResponseEntity.ok(response);
    }

    // ============================================================
    // DELETE
    // ============================================================

    @DeleteMapping("/{ambulanceId}")
    public ResponseEntity<Void> deleteAmbulance(
            @PathVariable String ambulanceId
    ) {
        Long userId = SecurityUtils.currentUserId();
        ambulanceService.delete(userId, ambulanceId);
        return ResponseEntity.noContent().build();
    }

    // ============================================================
    // STATUS & LOGGING
    // ============================================================

    @PatchMapping("/{ambulanceId}/status")
    public ResponseEntity<AmbulanceResponse> updateAmbulanceStatus(
            @PathVariable String ambulanceId,
            @Valid @RequestBody AmbulanceStatusUpdateRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        AmbulanceResponse response = ambulanceService.updateStatus(userId, ambulanceId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{ambulanceId}/status-history")
    public ResponseEntity<List<AmbulanceStatusHistoryResponse>> getAmbulanceStatusHistory(
            @PathVariable String ambulanceId
    ) {
        Long userId = SecurityUtils.currentUserId();
        List<AmbulanceStatusHistoryResponse> response = ambulanceService.getStatusHistory(userId, ambulanceId);
        return ResponseEntity.ok(response);
    }
}
