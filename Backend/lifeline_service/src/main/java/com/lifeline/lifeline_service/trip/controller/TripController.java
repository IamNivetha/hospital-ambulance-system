package com.lifeline.lifeline_service.trip.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.trip.dto.TripCancelRequest;
import com.lifeline.lifeline_service.trip.dto.TripResponse;
import com.lifeline.lifeline_service.trip.dto.TripStatusUpdateRequest;
import com.lifeline.lifeline_service.trip.enums.ChangedByRole;
import com.lifeline.lifeline_service.trip.service.TripService;
import com.lifeline.lifeline_service.ambulance.dto.AiRouteOptimizationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    /**
     * POST /api/trips/dispatch
     * Admin dispatches a trip from an emergency request.
     * Body params: requestId, driverId, ambulanceId, hospitalOrganizationId
     */
    @PostMapping("/dispatch")
    public ResponseEntity<TripResponse> dispatch(
            @RequestParam String requestId,
            @RequestParam String driverId,
            @RequestParam String ambulanceId,
            @RequestParam(required = false) String hospitalOrganizationId
    ) {
        Long userId = SecurityUtils.currentUserId();
        TripResponse response = tripService.dispatch(requestId, driverId, ambulanceId,
                hospitalOrganizationId, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** GET /api/trips/{tripId} — get trip details */
    @GetMapping("/{tripId}")
    public ResponseEntity<TripResponse> getTrip(@PathVariable String tripId) {
        return ResponseEntity.ok(tripService.getTrip(tripId));
    }

    /** GET /api/trips/me — driver sees their own trips */
    @GetMapping("/me")
    public ResponseEntity<List<TripResponse>> myTrips() {
        Long userId = SecurityUtils.currentUserId();
        return ResponseEntity.ok(tripService.getMyTrips(userId));
    }

    /**
     * PATCH /api/trips/{tripId}/status
     * Driver advances trip through lifecycle statuses.
     */
    @PatchMapping("/{tripId}/status")
    public ResponseEntity<TripResponse> updateStatus(
            @PathVariable String tripId,
            @Valid @RequestBody TripStatusUpdateRequest req
    ) {
        Long userId = SecurityUtils.currentUserId();
        TripResponse response = tripService.updateStatus(tripId, req, userId, ChangedByRole.DRIVER);
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/trips/{tripId}/cancel
     * Driver cancels the trip with a reason.
     */
    @PostMapping("/{tripId}/cancel")
    public ResponseEntity<TripResponse> cancelTrip(
            @PathVariable String tripId,
            @Valid @RequestBody TripCancelRequest req
    ) {
        Long userId = SecurityUtils.currentUserId();
        TripResponse response = tripService.cancelTrip(tripId, req, userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{tripId}/cancel-by-patient")
    public ResponseEntity<TripResponse> cancelTripByPatient(
            @PathVariable String tripId,
            @Valid @RequestBody com.lifeline.lifeline_service.trip.dto.PatientCancelTripRequest req
    ) {
        Long userId = SecurityUtils.currentUserId();
        TripResponse response = tripService.cancelTripByPatient(tripId, req, userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{tripId}/reject")
    public ResponseEntity<TripResponse> rejectTrip(
            @PathVariable String tripId,
            @Valid @RequestBody com.lifeline.lifeline_service.trip.dto.DriverRejectRequest req
    ) {
        Long userId = SecurityUtils.currentUserId();
        TripResponse response = tripService.rejectTrip(tripId, req, userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{tripId}/contact-attempt")
    public ResponseEntity<Void> recordContactAttempt(@PathVariable String tripId) {
        Long userId = SecurityUtils.currentUserId();
        tripService.recordContactAttempt(tripId, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{tripId}/driver-cancel")
    public ResponseEntity<TripResponse> driverCancel(
            @PathVariable String tripId,
            @Valid @RequestBody com.lifeline.lifeline_service.trip.dto.TripCancelRequest req
    ) {
        Long userId = SecurityUtils.currentUserId();
        TripResponse response = tripService.driverCancel(tripId, req, userId);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/trips/{tripId}/route
     * Get the dynamically optimized road route and ETA between driver's live GPS and patient's GPS.
     */
    @GetMapping("/{tripId}/route")
    public ResponseEntity<AiRouteOptimizationResponse> getTripRoute(@PathVariable String tripId) {
        return ResponseEntity.ok(tripService.getActiveTripRoute(tripId));
    }
}
