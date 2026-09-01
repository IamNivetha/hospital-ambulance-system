package com.lifeline.lifeline_service.driver.dto;

import com.lifeline.lifeline_service.driver.enums.DriverRegistrationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverApprovalRequest {

    @NotNull(message = "Approval status is required")
    private DriverRegistrationStatus status;

    private String rejectionReason;
}
