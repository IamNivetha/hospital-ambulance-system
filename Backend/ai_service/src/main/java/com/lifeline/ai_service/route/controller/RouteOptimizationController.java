package com.lifeline.ai_service.route.controller;

import com.lifeline.ai_service.route.dto.RouteOptimizationRequest;
import com.lifeline.ai_service.route.dto.RouteOptimizationResponse;
import com.lifeline.ai_service.route.service.RouteOptimizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai/routes")
@RequiredArgsConstructor
public class RouteOptimizationController {

    private final RouteOptimizationService routeService;

    @PostMapping("/optimize")
    public ResponseEntity<RouteOptimizationResponse> optimizeRoute(
            @Valid @RequestBody RouteOptimizationRequest request
    ) {
        RouteOptimizationResponse response = routeService.calculateRoute(request);
        return ResponseEntity.ok(response);
    }
}
