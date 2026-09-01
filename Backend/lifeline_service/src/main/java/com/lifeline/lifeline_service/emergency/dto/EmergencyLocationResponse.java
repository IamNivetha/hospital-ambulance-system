package com.lifeline.lifeline_service.emergency.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyLocationResponse {
    private String requestId;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime updatedAt;
}
