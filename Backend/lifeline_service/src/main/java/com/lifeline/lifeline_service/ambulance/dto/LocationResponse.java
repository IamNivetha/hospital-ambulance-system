package com.lifeline.lifeline_service.ambulance.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationResponse {
    private String ambulanceId;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private BigDecimal speed;
    private BigDecimal direction;
    /** Time the DB row was last updated (ambulance_current_location.updated_at) */
    private LocalDateTime updatedAt;
}
