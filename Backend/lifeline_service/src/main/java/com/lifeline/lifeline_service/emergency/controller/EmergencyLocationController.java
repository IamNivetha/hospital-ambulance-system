package com.lifeline.lifeline_service.emergency.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.emergency.dto.EmergencyLocationUpdateRequest;
import com.lifeline.lifeline_service.emergency.dto.EmergencyLocationResponse;
import com.lifeline.lifeline_service.emergency.service.EmergencyLocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emergency/{requestId}/location")
@RequiredArgsConstructor
public class EmergencyLocationController {

    private final EmergencyLocationService locationService;

    @PutMapping
    public ResponseEntity<EmergencyLocationResponse> updateLocation(
            @PathVariable String requestId,
            @Valid @RequestBody EmergencyLocationUpdateRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        EmergencyLocationResponse response = locationService.updateLocation(userId, requestId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<EmergencyLocationResponse> getLocation(
            @PathVariable String requestId
    ) {
        Long userId = SecurityUtils.currentUserId();
        EmergencyLocationResponse response = locationService.getLocation(userId, requestId);
        return ResponseEntity.ok(response);
    }
}
