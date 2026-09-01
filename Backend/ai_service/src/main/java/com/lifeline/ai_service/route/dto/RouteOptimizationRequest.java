package com.lifeline.ai_service.route.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteOptimizationRequest {

    @NotNull(message = "Origin latitude is required")
    @DecimalMin(value = "-90.0", message = "Origin latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Origin latitude must be between -90 and 90")
    private BigDecimal originLatitude;

    @NotNull(message = "Origin longitude is required")
    @DecimalMin(value = "-180.0", message = "Origin longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Origin longitude must be between -180 and 180")
    private BigDecimal originLongitude;

    @NotNull(message = "Destination latitude is required")
    @DecimalMin(value = "-90.0", message = "Destination latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Destination latitude must be between -90 and 90")
    private BigDecimal destinationLatitude;

    @NotNull(message = "Destination longitude is required")
    @DecimalMin(value = "-180.0", message = "Destination longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Destination longitude must be between -180 and 180")
    private BigDecimal destinationLongitude;
}
