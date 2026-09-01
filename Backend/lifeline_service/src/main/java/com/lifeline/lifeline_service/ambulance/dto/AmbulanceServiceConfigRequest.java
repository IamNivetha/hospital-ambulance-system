package com.lifeline.lifeline_service.ambulance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalTime;

@Data
public class AmbulanceServiceConfigRequest {

    @NotNull(message = "providesAmbulanceService is required")
    private Boolean providesAmbulanceService;

    @NotNull(message = "service24x7 is required")
    private Boolean service24x7;

    private LocalTime operatingFrom;

    private LocalTime operatingTo;

    @DecimalMin(value = "0.0", message = "Service radius must be non-negative")
    private BigDecimal serviceRadiusKm;

    @Min(value = 0, message = "Average response time must be non-negative")
    private Integer averageResponseTimeMinutes;

    @DecimalMin(value = "0.0", message = "Base fare must be non-negative")
    private BigDecimal baseFare;

    @DecimalMin(value = "0.0", message = "Per km charge must be non-negative")
    private BigDecimal perKmCharge;

    @DecimalMin(value = "0.0", message = "Waiting charge must be non-negative")
    private BigDecimal waitingCharge;

    @DecimalMin(value = "0.0", message = "Oxygen equipment charge must be non-negative")
    private BigDecimal oxygenEquipmentCharge;

    @DecimalMin(value = "0.0", message = "Ventilator equipment charge must be non-negative")
    private BigDecimal ventilatorEquipmentCharge;

    @DecimalMin(value = "0.0", message = "Other equipment charge must be non-negative")
    private BigDecimal otherEquipmentCharge;

    @Size(max = 30, message = "Ambulance emergency helpline must not exceed 30 characters")
    private String ambulanceEmergencyHelpline;

    @NotNull(message = "financialAidAvailable is required")
    private Boolean financialAidAvailable;

    @DecimalMin(value = "0.0", message = "Financial aid max amount must be non-negative")
    private BigDecimal financialAidMaxAmount;

    private String eligibilityCriteria;
}
