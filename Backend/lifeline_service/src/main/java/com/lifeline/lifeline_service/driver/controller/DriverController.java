package com.lifeline.lifeline_service.driver.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.driver.dto.*;
import com.lifeline.lifeline_service.driver.enums.DriverStatus;
import com.lifeline.lifeline_service.driver.service.DriverService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    @PostMapping
    public ResponseEntity<DriverResponse> register(
            @Valid @RequestBody DriverRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        DriverResponse response = driverService.register(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<DriverResponse> getMyProfile() {
        Long userId = SecurityUtils.currentUserId();
        DriverResponse response = driverService.getMyProfile(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/me")
    public ResponseEntity<DriverResponse> updateMyProfile(
            @Valid @RequestBody DriverRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        DriverResponse response = driverService.updateMyProfile(userId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/me/status")
    public ResponseEntity<DriverResponse> updateStatus(
            @Valid @RequestBody DriverStatusUpdateRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        DriverResponse response = driverService.updateStatus(userId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<DriverResponse>> listDrivers(
            @RequestParam(value = "status", required = false) DriverStatus status
    ) {
        Long userId = SecurityUtils.currentUserId();
        List<DriverResponse> response = driverService.listDrivers(userId, status);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{driverId}/approve")
    public ResponseEntity<DriverResponse> approveDriver(
            @PathVariable String driverId,
            @Valid @RequestBody DriverApprovalRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        DriverResponse response = driverService.approveDriver(userId, driverId, request);
        return ResponseEntity.ok(response);
    }
}
