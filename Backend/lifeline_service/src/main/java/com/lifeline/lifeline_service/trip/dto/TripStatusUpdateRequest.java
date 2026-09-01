package com.lifeline.lifeline_service.trip.dto;

import com.lifeline.lifeline_service.trip.enums.TripStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripStatusUpdateRequest {

    @NotNull(message = "New status is required")
    private TripStatus newStatus;

    private String remarks;
}
