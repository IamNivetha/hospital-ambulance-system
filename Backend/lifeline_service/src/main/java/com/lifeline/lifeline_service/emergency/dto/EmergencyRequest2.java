package com.lifeline.lifeline_service.emergency.dto;

import com.lifeline.lifeline_service.emergency.enums.EmergencySeverity;
import com.lifeline.lifeline_service.emergency.enums.RequesterType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyRequest2 {

    @NotNull(message = "Requester type is required")
    private RequesterType requesterType;

    private String requesterName;
    private String requesterPhone;

    @NotBlank(message = "Emergency type is required")
    private String emergencyType;

    private EmergencySeverity manualSeverityHint;

    @Min(0) @Max(150)
    private Short patientAgeAtRequest;

    private Boolean isConscious;
    private Boolean needsOxygen;
    private String symptoms;

    @NotBlank(message = "Pickup address is required")
    private String pickupAddress;

    @NotNull(message = "Pickup latitude is required")
    @DecimalMin("-90.0") @DecimalMax("90.0")
    private BigDecimal pickupLat;

    @NotNull(message = "Pickup longitude is required")
    @DecimalMin("-180.0") @DecimalMax("180.0")
    private BigDecimal pickupLng;
}
