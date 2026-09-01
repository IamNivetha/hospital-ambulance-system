package com.lifeline.lifeline_service.driver.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.driver.dto.DriverLicenseRequest;
import com.lifeline.lifeline_service.driver.dto.DriverLicenseResponse;
import com.lifeline.lifeline_service.driver.dto.DriverApprovalHistoryResponse;
import com.lifeline.lifeline_service.driver.service.DriverLicenseService;
import com.lifeline.lifeline_service.driver.service.DriverService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class DriverLicenseController {

    private final DriverLicenseService licenseService;
    private final DriverService driverService;

    @PostMapping("/api/drivers/me/license")
    public ResponseEntity<DriverLicenseResponse> submitLicense(
            @Valid @RequestBody DriverLicenseRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        DriverLicenseResponse response = licenseService.submitLicense(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/drivers/me/license")
    public ResponseEntity<DriverLicenseResponse> getMyLicense() {
        Long userId = SecurityUtils.currentUserId();
        DriverLicenseResponse response = licenseService.getMyLicense(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/admin/drivers/{driverId}/license")
    public ResponseEntity<DriverLicenseResponse> getDriverLicenseForAdmin(
            @PathVariable String driverId
    ) {
        Long adminUserId = SecurityUtils.currentUserId();
        DriverLicenseResponse response = licenseService.getDriverLicenseForAdmin(adminUserId, driverId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/admin/drivers/{driverId}/license/approve")
    public ResponseEntity<DriverLicenseResponse> approveLicense(
            @PathVariable String driverId
    ) {
        Long adminUserId = SecurityUtils.currentUserId();
        DriverLicenseResponse response = licenseService.verifyLicense(adminUserId, driverId, true);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/admin/drivers/{driverId}/license/reject")
    public ResponseEntity<DriverLicenseResponse> rejectLicense(
            @PathVariable String driverId
    ) {
        Long adminUserId = SecurityUtils.currentUserId();
        DriverLicenseResponse response = licenseService.verifyLicense(adminUserId, driverId, false);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/admin/drivers/{driverId}/approval-history")
    public ResponseEntity<List<DriverApprovalHistoryResponse>> getDriverApprovalHistory(
            @PathVariable String driverId
    ) {
        Long adminUserId = SecurityUtils.currentUserId();
        List<DriverApprovalHistoryResponse> response = driverService.getDriverApprovalHistory(adminUserId, driverId);
        return ResponseEntity.ok(response);
    }
}
