package com.lifeline.lifeline_service.driver.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.driver.dto.*;
import com.lifeline.lifeline_service.driver.service.DriverShiftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/drivers/me")
@RequiredArgsConstructor
public class DriverShiftController {

    private final DriverShiftService shiftService;

    // ============================================================
    // VEHICLE ASSIGNMENTS
    // ============================================================

    @PostMapping("/assignments")
    public ResponseEntity<AmbulanceAssignmentResponse> assignAmbulance(
            @Valid @RequestBody AmbulanceAssignmentRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        AmbulanceAssignmentResponse response = shiftService.assignAmbulance(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/assignments")
    public ResponseEntity<Void> releaseAmbulance(
            @Valid @RequestBody(required = false) AmbulanceReleaseRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        AmbulanceReleaseRequest actualRequest = request != null ? request : new AmbulanceReleaseRequest();
        shiftService.releaseAmbulance(userId, actualRequest);
        return ResponseEntity.noContent().build();
    }

    // ============================================================
    // SHIFTS
    // ============================================================

    @PostMapping("/shifts")
    public ResponseEntity<ShiftResponse> startShift(
            @Valid @RequestBody ShiftStartRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        ShiftResponse response = shiftService.startShift(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/shifts/complete")
    public ResponseEntity<ShiftResponse> completeShift() {
        Long userId = SecurityUtils.currentUserId();
        ShiftResponse response = shiftService.completeShift(userId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/shifts/cancel")
    public ResponseEntity<ShiftResponse> cancelShift() {
        Long userId = SecurityUtils.currentUserId();
        ShiftResponse response = shiftService.cancelShift(userId);
        return ResponseEntity.ok(response);
    }

    // ============================================================
    // OFFLINE LOGS
    // ============================================================

    @PostMapping("/offline")
    public ResponseEntity<DriverOfflineResponse> goOffline(
            @Valid @RequestBody DriverOfflineRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        DriverOfflineResponse response = shiftService.goOffline(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/online")
    public ResponseEntity<Void> goOnline() {
        Long userId = SecurityUtils.currentUserId();
        shiftService.goOnline(userId);
        return ResponseEntity.noContent().build();
    }
}
