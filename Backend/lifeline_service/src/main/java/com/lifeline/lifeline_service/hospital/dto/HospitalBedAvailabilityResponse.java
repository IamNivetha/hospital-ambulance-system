package com.lifeline.lifeline_service.hospital.dto;

import com.lifeline.lifeline_service.hospital.enums.WardType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalBedAvailabilityResponse {
    private String organizationId;
    private WardType wardType;
    private Integer totalBeds;
    private Integer occupiedCount;
    private Integer reservedCount;
    private Integer lockedCount;
    private Integer availableCount;
    private LocalDateTime updatedAt;
}
