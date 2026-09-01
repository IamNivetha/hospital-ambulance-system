package com.lifeline.lifeline_service.organization.dto;

import com.lifeline.lifeline_service.organization.enums.ReviewAction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationReviewHistoryResponse {
    private String reviewId;
    private String registrationRequestId;
    private Long reviewedBy;
    private ReviewAction action;
    private String reason;
    private LocalDateTime reviewedAt;
}
