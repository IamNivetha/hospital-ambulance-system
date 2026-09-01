package com.lifeline.lifeline_service.ambulance.dto;

import com.lifeline.lifeline_service.ambulance.enums.AmbulanceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceCandidate {
    private String ambulanceId;
    private String driverId;
    private AmbulanceType ambulanceType;
    private String organizationId;
    private String providerType;
    private BigDecimal driverLatitude;
    private BigDecimal driverLongitude;
    private LocalDateTime locationUpdatedAt;
    private double haversineDistanceKm;
    
    private Double roadDistanceKm;
    private Integer estimatedDurationMinutes;
    private boolean routeAvailable;
}
