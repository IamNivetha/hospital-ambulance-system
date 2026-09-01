package com.lifeline.lifeline_service.trip.controller;

import com.lifeline.lifeline_service.trip.dto.BedReassignRequest;
import com.lifeline.lifeline_service.trip.dto.BedReleaseRequest;
import com.lifeline.lifeline_service.trip.dto.BedReservationRequest;
import com.lifeline.lifeline_service.trip.dto.BedReservationResponse;
import com.lifeline.lifeline_service.trip.service.BedReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bed-reservations")
@RequiredArgsConstructor
public class BedReservationController {

    private final BedReservationService service;

    /**
     * POST /api/bed-reservations/lock
     * Lock a bed at a hospital for a trip.
     * Body: { tripId, organizationId, wardType }
     */
    @PostMapping("/lock")
    public ResponseEntity<BedReservationResponse> lockBed(
            @Valid @RequestBody BedReservationRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.lockBed(request));
    }

    /**
     * POST /api/bed-reservations/release
     * Release the locked bed back to the hospital pool.
     * Body: { tripId, releaseReason }
     */
    @PostMapping("/release")
    public ResponseEntity<BedReservationResponse> releaseBed(
            @Valid @RequestBody BedReleaseRequest request
    ) {
        return ResponseEntity.ok(service.releaseBed(request));
    }

    /**
     * POST /api/bed-reservations/confirm/{tripId}
     * Confirm a locked bed (patient handed over) — moves bed from locked → confirmed + occupied.
     */
    @PostMapping("/confirm/{tripId}")
    public ResponseEntity<BedReservationResponse> confirmBed(@PathVariable String tripId) {
        return ResponseEntity.ok(service.confirmBed(tripId));
    }

    /**
     * POST /api/bed-reservations/reassign
     * Atomic hospital swap — release old hospital bed + lock new hospital bed in one transaction.
     * Body: { tripId, newOrganizationId, wardType, reason }
     */
    @PostMapping("/reassign")
    public ResponseEntity<BedReservationResponse> reassignHospital(
            @Valid @RequestBody BedReassignRequest request
    ) {
        return ResponseEntity.ok(service.reassignHospital(request));
    }

    /**
     * GET /api/bed-reservations/trip/{tripId}
     * Get all reservation records (any status) for a trip.
     */
    @GetMapping("/trip/{tripId}")
    public ResponseEntity<List<BedReservationResponse>> getByTrip(@PathVariable String tripId) {
        return ResponseEntity.ok(service.getByTrip(tripId));
    }

    /**
     * GET /api/bed-reservations/hospital/{organizationId}/locked
     * Get all currently locked beds for a hospital org.
     */
    @GetMapping("/hospital/{organizationId}/locked")
    public ResponseEntity<List<BedReservationResponse>> getLockedByHospital(
            @PathVariable String organizationId
    ) {
        return ResponseEntity.ok(service.getLockedByHospital(organizationId));
    }
}
