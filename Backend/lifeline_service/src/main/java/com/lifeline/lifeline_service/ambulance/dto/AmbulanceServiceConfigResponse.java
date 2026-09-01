package com.lifeline.lifeline_service.ambulance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceServiceConfigResponse {

    private Long serviceConfigId;
    private String organizationId;
    private Boolean providesAmbulanceService;
    private Boolean service24x7;
    private LocalTime operatingFrom;
    private LocalTime operatingTo;
    private BigDecimal serviceRadiusKm;
    private Integer averageResponseTimeMinutes;
    private BigDecimal baseFare;
    private BigDecimal perKmCharge;
    private BigDecimal waitingCharge;
    private BigDecimal oxygenEquipmentCharge;
    private BigDecimal ventilatorEquipmentCharge;
    private BigDecimal otherEquipmentCharge;
    private String ambulanceEmergencyHelpline;
    private Boolean financialAidAvailable;
    private BigDecimal financialAidMaxAmount;
    private String eligibilityCriteria;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
