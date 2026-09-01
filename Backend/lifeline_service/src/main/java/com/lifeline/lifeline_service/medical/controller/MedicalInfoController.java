package com.lifeline.lifeline_service.medical.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.medical.dto.MedicalInfoRequest;
import com.lifeline.lifeline_service.medical.dto.MedicalInfoResponse;
import com.lifeline.lifeline_service.medical.service.MedicalInfoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients/me/medical-info")
@RequiredArgsConstructor
public class MedicalInfoController {

    private final MedicalInfoService medicalInfoService;

    @GetMapping
    public ResponseEntity<MedicalInfoResponse> get() {
        return ResponseEntity.ok(medicalInfoService.getForUser(SecurityUtils.currentUserId()));
    }

    @PutMapping
    public ResponseEntity<MedicalInfoResponse> upsert(@Valid @RequestBody MedicalInfoRequest request) {
        return ResponseEntity.ok(medicalInfoService.upsert(SecurityUtils.currentUserId(), request));
    }

    @DeleteMapping
    public ResponseEntity<Void> delete() {
        medicalInfoService.softDelete(SecurityUtils.currentUserId());
        return ResponseEntity.noContent().build();
    }
}
