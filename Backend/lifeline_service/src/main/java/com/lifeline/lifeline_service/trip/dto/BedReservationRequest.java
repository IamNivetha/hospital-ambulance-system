package com.lifeline.lifeline_service.trip.dto;

import com.lifeline.lifeline_service.hospital.enums.WardType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BedReservationRequest {

    @NotBlank(message = "Trip ID is required")
    private String tripId;

    @NotBlank(message = "Hospital organization ID is required")
    private String organizationId;

    @NotNull(message = "Ward type is required")
    private WardType wardType;
}
