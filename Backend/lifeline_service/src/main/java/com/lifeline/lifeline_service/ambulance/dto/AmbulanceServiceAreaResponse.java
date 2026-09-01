package com.lifeline.lifeline_service.ambulance.dto;

import com.lifeline.lifeline_service.ambulance.enums.CoverageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceServiceAreaResponse {
    private Long serviceAreaId;
    private String organizationId;
    private CoverageType coverageType;
    private List<String> specificAreas;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
