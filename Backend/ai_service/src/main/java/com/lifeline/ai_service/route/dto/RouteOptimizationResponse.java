package com.lifeline.ai_service.route.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteOptimizationResponse {
    private Double roadDistanceKm;
    private Integer estimatedDurationMinutes;
    private boolean routeAvailable;
}
