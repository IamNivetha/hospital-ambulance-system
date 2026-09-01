package com.lifeline.lifeline_service.ambulance.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripLocationUpdate {
    private String tripId;
    private String ambulanceId;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Double speed;
    private Double direction;
    private Instant timestamp;
}
