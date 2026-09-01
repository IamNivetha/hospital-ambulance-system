package com.lifeline.lifeline_service.ambulance.dto;

import com.lifeline.lifeline_service.ambulance.enums.MaintenanceStatus;
import com.lifeline.lifeline_service.ambulance.enums.MaintenanceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceResponse {
    private String maintenanceId;
    private String ambulanceId;
    private MaintenanceType maintenanceType;
    private String description;
    private LocalDate maintenanceDate;
    private BigDecimal cost;
    private LocalDate nextMaintenanceDate;
    private MaintenanceStatus status;
    private String performedBy;
    private String notes;
    private LocalDateTime completedAt;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
