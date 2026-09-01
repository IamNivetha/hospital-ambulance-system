package com.lifeline.lifeline_service.ambulance.controller;

import com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceConfigRequest;
import com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceConfigResponse;
import com.lifeline.lifeline_service.ambulance.service.AmbulanceServiceConfigService;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ambulance-service-config")
@RequiredArgsConstructor
public class AmbulanceServiceConfigController {

    private final AmbulanceServiceConfigService serviceConfigService;

    // ============================================================
    // CREATE
    // ============================================================

    @PostMapping
    public ResponseEntity<AmbulanceServiceConfigResponse> createConfig(
            @Valid @RequestBody AmbulanceServiceConfigRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        AmbulanceServiceConfigResponse response = serviceConfigService.create(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ============================================================
    // READ
    // ============================================================

    @GetMapping
    public ResponseEntity<AmbulanceServiceConfigResponse> getConfig() {
        Long userId = SecurityUtils.currentUserId();
        AmbulanceServiceConfigResponse response = serviceConfigService.get(userId);
        return ResponseEntity.ok(response);
    }

    // ============================================================
    // UPDATE
    // ============================================================

    @PutMapping
    public ResponseEntity<AmbulanceServiceConfigResponse> updateConfig(
            @Valid @RequestBody AmbulanceServiceConfigRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        AmbulanceServiceConfigResponse response = serviceConfigService.update(userId, request);
        return ResponseEntity.ok(response);
    }
}
