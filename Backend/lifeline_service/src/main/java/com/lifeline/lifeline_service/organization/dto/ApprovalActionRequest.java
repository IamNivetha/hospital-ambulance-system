package com.lifeline.lifeline_service.organization.dto;

import lombok.Data;

/** reason is required when rejecting - enforced in OrganizationService, not here, since it's conditional on the action. */
@Data
public class ApprovalActionRequest {
    private String reason;
}
