package com.lifeline.lifeline_service.ambulance.controller;

import com.lifeline.lifeline_service.ambulance.dto.AmbulanceFleetCountRequest;
import com.lifeline.lifeline_service.ambulance.dto.AmbulanceFleetCountResponse;
import com.lifeline.lifeline_service.ambulance.service.AmbulanceFleetCountService;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ambulance-fleet-counts")
@RequiredArgsConstructor
public class AmbulanceFleetCountController {

    private final AmbulanceFleetCountService fleetCountService;

    // ============================================================
    // CREATE
    // ============================================================

    @PostMapping
    public ResponseEntity<AmbulanceFleetCountResponse> createFleetCount(
            @Valid @RequestBody AmbulanceFleetCountRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        AmbulanceFleetCountResponse response = fleetCountService.create(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ============================================================
    // LIST
    // ============================================================

    @GetMapping
    public ResponseEntity<List<AmbulanceFleetCountResponse>> listFleetCounts() {
        Long userId = SecurityUtils.currentUserId();
        List<AmbulanceFleetCountResponse> response = fleetCountService.list(userId);
        return ResponseEntity.ok(response);
    }

    // ============================================================
    // UPDATE
    // ============================================================

    @PutMapping("/{fleetCountId}")
    public ResponseEntity<AmbulanceFleetCountResponse> updateFleetCount(
            @PathVariable Long fleetCountId,
            @Valid @RequestBody AmbulanceFleetCountRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        AmbulanceFleetCountResponse response = fleetCountService.update(userId, fleetCountId, request);
        return ResponseEntity.ok(response);
    }

    // ============================================================
    // DELETE
    // ============================================================

    @DeleteMapping("/{fleetCountId}")
    public ResponseEntity<Void> deleteFleetCount(
            @PathVariable Long fleetCountId
    ) {
        Long userId = SecurityUtils.currentUserId();
        fleetCountService.delete(userId, fleetCountId);
        return ResponseEntity.noContent().build();
    }
}
