package com.lifeline.lifeline_service.ambulance.controller;

import com.lifeline.lifeline_service.ambulance.dto.LocationResponse;
import com.lifeline.lifeline_service.ambulance.dto.LocationUpdateRequest;
import com.lifeline.lifeline_service.ambulance.service.AmbulanceLocationService;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ambulances")
@RequiredArgsConstructor
public class AmbulanceLocationController {

    private final AmbulanceLocationService locationService;

    /**
     * PUT /api/ambulances/me/location
     * Ingest a live GPS coordinate update.
     * Caller must be the driver assigned to this ambulance.
     */
    @PutMapping("/me/location")
    public ResponseEntity<LocationResponse> updateLocation(
            @Valid @RequestBody LocationUpdateRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        LocationResponse response = locationService.updateLocation(userId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/ambulances/{ambulanceId}/location
     * Retrieve the most recent known coordinates for an ambulance.
     * Caller must belong to the same organization as the ambulance.
     */
    @GetMapping("/{ambulanceId}/location")
    public ResponseEntity<LocationResponse> getCurrentLocation(
            @PathVariable String ambulanceId
    ) {
        Long userId = SecurityUtils.currentUserId();
        LocationResponse response = locationService.getCurrentLocation(userId, ambulanceId);
        return ResponseEntity.ok(response);
    }
}
