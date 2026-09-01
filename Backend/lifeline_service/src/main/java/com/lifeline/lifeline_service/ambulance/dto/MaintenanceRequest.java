package com.lifeline.lifeline_service.ambulance.dto;

import com.lifeline.lifeline_service.ambulance.enums.MaintenanceStatus;
import com.lifeline.lifeline_service.ambulance.enums.MaintenanceType;
import jakarta.validation.constraints.NotNull;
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
public class MaintenanceRequest {

    @NotNull(message = "Maintenance type is required")
    private MaintenanceType maintenanceType;

    private String description;

    @NotNull(message = "Maintenance date is required")
    private LocalDate maintenanceDate;

    private BigDecimal cost;

    private LocalDate nextMaintenanceDate;

    private MaintenanceStatus status;

    private String performedBy;

    private String notes;

    private LocalDateTime completedAt;
}
