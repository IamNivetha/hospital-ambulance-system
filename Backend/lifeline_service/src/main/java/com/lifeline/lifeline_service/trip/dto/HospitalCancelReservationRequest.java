package com.lifeline.lifeline_service.trip.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalCancelReservationRequest {

    @NotBlank(message = "Reason is required")
    private String reason;

    @NotBlank(message = "External hospital name is required")
    private String externalHospitalName;

    @NotBlank(message = "External hospital address is required")
    private String externalHospitalAddress;

    private String externalHospitalPhone;
}
