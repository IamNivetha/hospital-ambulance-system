package com.lifeline.lifeline_service.driver.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceAssignmentRequest {

    @NotBlank(message = "Ambulance ID is required")
    private String ambulanceId;
}
