package com.lifeline.lifeline_service.hospital.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.hospital.dto.HospitalBedAvailabilityResponse;
import com.lifeline.lifeline_service.hospital.dto.HospitalBedRequest;
import com.lifeline.lifeline_service.hospital.dto.HospitalBedResponse;
import com.lifeline.lifeline_service.hospital.dto.HospitalDepartmentRequest;
import com.lifeline.lifeline_service.hospital.dto.HospitalDepartmentResponse;
import com.lifeline.lifeline_service.hospital.enums.WardType;
import com.lifeline.lifeline_service.hospital.service.HospitalService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hospitals")
@RequiredArgsConstructor
public class HospitalController {

    private final HospitalService hospitalService;

    // ================================================================
    // DEPARTMENTS
    // ================================================================

    /**
     * Create department for currently logged-in hospital.
     *
     * POST
     * /api/hospitals/me/departments
     *
     * Body:
     * {
     *     "departmentName": "Cardiology",
     *     "description": "Heart and cardiovascular care"
     * }
     */
    @PostMapping("/me/departments")
    public ResponseEntity<HospitalDepartmentResponse> createDepartment(
            @Valid @RequestBody HospitalDepartmentRequest request
    ) {

        Long userId = SecurityUtils.currentUserId();

        HospitalDepartmentResponse response =
                hospitalService.createDepartment(
                        userId,
                        request
                );

        return ResponseEntity.ok(response);
    }

    /**
     * Get all departments of a hospital.
     *
     * GET
     * /api/hospitals/{organizationId}/departments
     */
    @GetMapping("/{organizationId}/departments")
    public ResponseEntity<List<HospitalDepartmentResponse>> listDepartments(
            @PathVariable String organizationId
    ) {

        List<HospitalDepartmentResponse> departments =
                hospitalService.listDepartments(
                        organizationId
                );

        return ResponseEntity.ok(departments);
    }

    /**
     * Update department.
     *
     * PUT
     * /api/hospitals/me/departments/{departmentId}
     */
    @PutMapping("/me/departments/{departmentId}")
    public ResponseEntity<HospitalDepartmentResponse> updateDepartment(
            @PathVariable String departmentId,
            @Valid @RequestBody HospitalDepartmentRequest request
    ) {

        Long userId = SecurityUtils.currentUserId();

        HospitalDepartmentResponse response =
                hospitalService.updateDepartment(
                        userId,
                        departmentId,
                        request
                );

        return ResponseEntity.ok(response);
    }

    /**
     * Delete department.
     *
     * DELETE
     * /api/hospitals/me/departments/{departmentId}
     */
    @DeleteMapping("/me/departments/{departmentId}")
    public ResponseEntity<Void> deleteDepartment(
            @PathVariable String departmentId
    ) {

        Long userId = SecurityUtils.currentUserId();

        hospitalService.deleteDepartment(
                userId,
                departmentId
        );

        return ResponseEntity.noContent().build();
    }

    // ================================================================
    // BEDS / WARDS
    // ================================================================

    /**
     * Create or update ward.
     *
     * POST
     * /api/hospitals/me/beds
     */
    @PostMapping("/me/beds")
    public ResponseEntity<HospitalBedResponse> createOrUpdateWard(
            @Valid @RequestBody HospitalBedRequest request
    ) {

        Long userId = SecurityUtils.currentUserId();

        HospitalBedResponse response =
                hospitalService.createOrUpdateWard(
                        userId,
                        request
                );

        return ResponseEntity.ok(response);
    }

    /**
     * Get all wards/beds of a hospital.
     *
     * GET
     * /api/hospitals/{organizationId}/beds
     */
    @GetMapping("/{organizationId}/beds")
    public ResponseEntity<List<HospitalBedResponse>> listBeds(
            @PathVariable String organizationId
    ) {

        List<HospitalBedResponse> beds =
                hospitalService.listBeds(
                        organizationId
                );

        return ResponseEntity.ok(beds);
    }

    /**
     * Delete a ward.
     *
     * DELETE
     * /api/hospitals/me/beds/{wardType}
     */
    @DeleteMapping("/me/beds/{wardType}")
    public ResponseEntity<Void> deleteWard(
            @PathVariable WardType wardType
    ) {

        Long userId = SecurityUtils.currentUserId();

        hospitalService.deleteWard(
                userId,
                wardType
        );

        return ResponseEntity.noContent().build();
    }

    // ================================================================
    // BED AVAILABILITY
    // ================================================================

    /**
     * Get all bed availability information.
     *
     * GET
     * /api/hospitals/{organizationId}/bed-availability
     */
    @GetMapping("/{organizationId}/bed-availability")
    public ResponseEntity<List<HospitalBedAvailabilityResponse>> listAvailability(
            @PathVariable String organizationId
    ) {

        List<HospitalBedAvailabilityResponse> availability =
                hospitalService.listAvailability(
                        organizationId
                );

        return ResponseEntity.ok(availability);
    }

    /**
     * Get availability for a particular ward.
     *
     * GET
     * /api/hospitals/{organizationId}/bed-availability/{wardType}
     */
    @GetMapping("/{organizationId}/bed-availability/{wardType}")
    public ResponseEntity<HospitalBedAvailabilityResponse> getAvailability(
            @PathVariable String organizationId,
            @PathVariable WardType wardType
    ) {

        HospitalBedAvailabilityResponse response =
                hospitalService.getAvailability(
                        organizationId,
                        wardType
                );

        return ResponseEntity.ok(response);
    }
}