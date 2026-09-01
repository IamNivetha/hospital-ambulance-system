package com.lifeline.lifeline_service.trip.dto;

import com.lifeline.lifeline_service.trip.enums.PatientCancelReason;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientCancelTripRequest {

    @NotNull(message = "Cancellation reason is required")
    private PatientCancelReason reason;

    private String reasonDetail;
}
