package com.lifeline.lifeline_service.trip.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import com.lifeline.lifeline_service.hospital.enums.WardType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BedReassignRequest {

    @NotBlank(message = "Trip ID is required")
    private String tripId;

    @NotBlank(message = "New hospital organization ID is required")
    private String newOrganizationId;

    @NotNull(message = "Ward type is required")
    private WardType wardType;

    private String reason;
}
