package com.lifeline.lifeline_service.emergency.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.emergency.dto.EmergencyRequest2;
import com.lifeline.lifeline_service.emergency.dto.EmergencyResponse;
import com.lifeline.lifeline_service.emergency.service.EmergencyRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class EmergencyRequestController {

    private final EmergencyRequestService service;

    /** Patient submits an emergency request */
    @PostMapping({"/api/emergency-requests", "/api/emergencies/sos"})
    public ResponseEntity<EmergencyResponse> create(@Valid @RequestBody EmergencyRequest2 req) {
        Long patientId = SecurityUtils.currentUserId();
        EmergencyResponse response = service.createRequest(patientId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** Get a specific emergency request by ID */
    @GetMapping("/api/emergency-requests/{requestId}")
    public ResponseEntity<EmergencyResponse> getById(@PathVariable String requestId) {
        return ResponseEntity.ok(service.getById(requestId));
    }

    /** Get all emergency requests for the current patient */
    @GetMapping("/api/emergency-requests/me")
    public ResponseEntity<List<EmergencyResponse>> myRequests() {
        Long patientId = SecurityUtils.currentUserId();
        return ResponseEntity.ok(service.getByPatient(patientId));
    }

    /** Admin: list all pending emergency requests */
    @GetMapping("/api/emergency-requests/pending")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<EmergencyResponse>> getPending() {
        return ResponseEntity.ok(service.getPending());
    }
}
