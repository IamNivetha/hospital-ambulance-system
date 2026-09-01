package com.lifeline.lifeline_service.ambulance.controller;

import com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceAreaRequest;
import com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceAreaResponse;
import com.lifeline.lifeline_service.ambulance.service.AmbulanceServiceAreaService;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ambulance-service-areas")
@RequiredArgsConstructor
public class AmbulanceServiceAreaController {

    private final AmbulanceServiceAreaService serviceAreaService;

    @PostMapping
    public ResponseEntity<AmbulanceServiceAreaResponse> create(
            @Valid @RequestBody AmbulanceServiceAreaRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        AmbulanceServiceAreaResponse response = serviceAreaService.create(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<AmbulanceServiceAreaResponse> get() {
        Long userId = SecurityUtils.currentUserId();
        AmbulanceServiceAreaResponse response = serviceAreaService.get(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping
    public ResponseEntity<AmbulanceServiceAreaResponse> update(
            @Valid @RequestBody AmbulanceServiceAreaRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        AmbulanceServiceAreaResponse response = serviceAreaService.update(userId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping
    public ResponseEntity<Void> delete() {
        Long userId = SecurityUtils.currentUserId();
        serviceAreaService.delete(userId);
        return ResponseEntity.noContent().build();
    }
}
