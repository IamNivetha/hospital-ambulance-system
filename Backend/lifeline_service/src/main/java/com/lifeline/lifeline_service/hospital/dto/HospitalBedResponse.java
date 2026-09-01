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
public class HospitalBedResponse {
    private String hospitalBedId;
    private String organizationId;
    private WardType wardType;
    private String wardName;
    private Integer generalBeds;
    private Integer privateBeds;
    private Integer deluxeBeds;
    private Integer semiPrivateBeds;
    private Integer vipBeds;
    private Integer totalBeds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
