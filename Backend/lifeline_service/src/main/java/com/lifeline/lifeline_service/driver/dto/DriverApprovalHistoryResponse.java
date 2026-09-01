package com.lifeline.lifeline_service.driver.dto;

import com.lifeline.lifeline_service.driver.enums.DriverApprovalAction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverApprovalHistoryResponse {
    private String approvalId;
    private String driverId;
    private Long approvedBy;
    private DriverApprovalAction action;
    private String reason;
    private LocalDateTime actionAt;
}
