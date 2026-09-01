package com.lifeline.lifeline_service.ambulance.dto;

import com.lifeline.lifeline_service.ambulance.enums.AmbulanceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceStatusUpdateRequest {

    @NotNull(message = "Ambulance status is required")
    private AmbulanceStatus status;

    private String remarks;
}
