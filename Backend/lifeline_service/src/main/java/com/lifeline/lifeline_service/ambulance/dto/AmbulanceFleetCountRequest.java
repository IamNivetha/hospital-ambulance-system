package com.lifeline.lifeline_service.ambulance.dto;

import com.lifeline.lifeline_service.ambulance.enums.FleetAmbulanceType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AmbulanceFleetCountRequest {

    @NotNull(message = "Ambulance type is required")
    private FleetAmbulanceType ambulanceType;

    @Size(max = 100, message = "Other ambulance type details must not exceed 100 characters")
    private String ambulanceTypeOther;

    @NotNull(message = "Fleet count is required")
    @Min(value = 0, message = "Fleet count must be non-negative")
    private Integer fleetCount;
}
