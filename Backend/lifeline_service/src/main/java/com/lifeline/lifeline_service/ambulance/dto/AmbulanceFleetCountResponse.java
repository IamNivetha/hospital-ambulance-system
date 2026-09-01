package com.lifeline.lifeline_service.ambulance.dto;

import com.lifeline.lifeline_service.ambulance.enums.FleetAmbulanceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceFleetCountResponse {

    private Long fleetCountId;
    private String organizationId;
    private FleetAmbulanceType ambulanceType;
    private String ambulanceTypeOther;
    private Integer fleetCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
