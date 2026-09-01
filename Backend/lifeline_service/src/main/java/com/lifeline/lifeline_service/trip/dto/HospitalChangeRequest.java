package com.lifeline.lifeline_service.trip.dto;

import com.lifeline.lifeline_service.hospital.enums.WardType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalChangeRequest {

    @NotBlank(message = "New hospital organization ID is required")
    private String newOrganizationId;

    @NotNull(message = "Ward type is required")
    private WardType wardType;

    private String reason;
}
