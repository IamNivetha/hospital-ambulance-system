package com.lifeline.lifeline_service.trip.dto;

import com.lifeline.lifeline_service.trip.enums.CancellationReason;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripCancelRequest {

    @NotNull(message = "Cancellation reason is required")
    private CancellationReason reason;

    private String reasonDetail;
}
