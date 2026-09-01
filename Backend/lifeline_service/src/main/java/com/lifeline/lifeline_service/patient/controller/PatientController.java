package com.lifeline.lifeline_service.patient.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.patient.dto.PatientRequest;
import com.lifeline.lifeline_service.patient.dto.PatientResponse;
import com.lifeline.lifeline_service.patient.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    @PostMapping("/me")
    public ResponseEntity<PatientResponse> createProfile(@Valid @RequestBody PatientRequest request) {
        Long userId = SecurityUtils.currentUserId();
        return ResponseEntity.ok(patientService.createProfile(userId, request));
    }

    @GetMapping("/me")
    public ResponseEntity<PatientResponse> getMyProfile() {
        Long userId = SecurityUtils.currentUserId();
        return ResponseEntity.ok(patientService.getByUserId(userId));
    }

    @PutMapping("/me")
    public ResponseEntity<PatientResponse> updateMyProfile(@Valid @RequestBody PatientRequest request) {
        Long userId = SecurityUtils.currentUserId();
        return ResponseEntity.ok(patientService.updateProfile(userId, request));
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMyProfile() {
        Long userId = SecurityUtils.currentUserId();
        patientService.deleteProfile(userId);
        return ResponseEntity.noContent().build();
    }

    // Used by hospital / driver / admin flows during dispatch, not by the patient themselves.
    @GetMapping("/{patientId}")
    public ResponseEntity<PatientResponse> getById(@PathVariable Long patientId) {
        return ResponseEntity.ok(patientService.getById(patientId));
    }
}
