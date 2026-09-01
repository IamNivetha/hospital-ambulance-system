package com.lifeline.lifeline_service.ambulance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiRouteOptimizationResponse {
    private Double roadDistanceKm;
    private Integer estimatedDurationMinutes;
    private boolean routeAvailable;
}
