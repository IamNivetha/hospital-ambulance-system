package com.lifeline.lifeline_service.ambulance.controller;

import com.lifeline.lifeline_service.ambulance.dto.MaintenanceRequest;
import com.lifeline.lifeline_service.ambulance.dto.MaintenanceResponse;
import com.lifeline.lifeline_service.ambulance.service.AmbulanceMaintenanceService;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ambulances/{ambulanceId}/maintenance")
@RequiredArgsConstructor
public class AmbulanceMaintenanceController {

    private final AmbulanceMaintenanceService maintenanceService;

    @PostMapping
    public ResponseEntity<MaintenanceResponse> logMaintenance(
            @PathVariable String ambulanceId,
            @Valid @RequestBody MaintenanceRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        MaintenanceResponse response = maintenanceService.logMaintenance(userId, ambulanceId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<MaintenanceResponse>> listMaintenanceHistory(
            @PathVariable String ambulanceId
    ) {
        Long userId = SecurityUtils.currentUserId();
        List<MaintenanceResponse> response = maintenanceService.listMaintenanceHistory(userId, ambulanceId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{maintenanceId}")
    public ResponseEntity<MaintenanceResponse> getMaintenanceDetail(
            @PathVariable String ambulanceId,
            @PathVariable String maintenanceId
    ) {
        Long userId = SecurityUtils.currentUserId();
        MaintenanceResponse response = maintenanceService.getMaintenanceDetail(userId, ambulanceId, maintenanceId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{maintenanceId}")
    public ResponseEntity<MaintenanceResponse> updateMaintenance(
            @PathVariable String ambulanceId,
            @PathVariable String maintenanceId,
            @Valid @RequestBody MaintenanceRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        MaintenanceResponse response = maintenanceService.updateMaintenance(userId, ambulanceId, maintenanceId, request);
        return ResponseEntity.ok(response);
    }
}
