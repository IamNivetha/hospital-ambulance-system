package com.lifeline.ai_service.hospital.controller;

import com.lifeline.ai_service.hospital.dto.HospitalRecommendationRequest;
import com.lifeline.ai_service.hospital.dto.HospitalRecommendationResponse;
import com.lifeline.ai_service.hospital.service.HospitalRecommendationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai/hospitals")
@RequiredArgsConstructor
public class HospitalRecommendationController {

    private final HospitalRecommendationService recommendationService;

    @PostMapping("/recommend")
    public ResponseEntity<HospitalRecommendationResponse> recommendHospitals(
            @Valid @RequestBody HospitalRecommendationRequest request
    ) {
        HospitalRecommendationResponse response = recommendationService.getRecommendations(request);
        return ResponseEntity.ok(response);
    }
}
