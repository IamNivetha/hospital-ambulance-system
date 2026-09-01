package com.lifeline.lifeline_service.trip.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BedReleaseRequest {

    @NotBlank(message = "Trip ID is required")
    private String tripId;

    private String releaseReason;
}
