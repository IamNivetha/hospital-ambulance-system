package com.lifeline.lifeline_service.trip.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.trip.dto.*;
import com.lifeline.lifeline_service.trip.service.HospitalReassignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips/{tripId}")
@RequiredArgsConstructor
public class HospitalReassignmentController {

    private final HospitalReassignmentService reassignmentService;

    @GetMapping("/hospital-options")
    public ResponseEntity<List<HospitalOption>> getHospitalOptions(
            @PathVariable String tripId
    ) {
        Long userId = SecurityUtils.currentUserId();
        List<HospitalOption> response = reassignmentService.getHospitalOptions(userId, tripId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/change-hospital")
    public ResponseEntity<TripHospitalReassignmentResponse> changeHospital(
            @PathVariable String tripId,
            @Valid @RequestBody HospitalChangeRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        TripHospitalReassignmentResponse response = reassignmentService.changeHospital(userId, tripId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/cancel-hospital-reservation")
    public ResponseEntity<TripHospitalReassignmentResponse> cancelHospitalReservation(
            @PathVariable String tripId,
            @Valid @RequestBody HospitalCancelReservationRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        TripHospitalReassignmentResponse response = reassignmentService.cancelHospitalReservation(userId, tripId, request);
        return ResponseEntity.ok(response);
    }
}
