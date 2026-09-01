package com.lifeline.lifeline_service.emergency.dto;

import com.lifeline.lifeline_service.emergency.enums.AiAssignmentType;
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
public class AiAssignmentLogResponse {
    private String aiLogId;
    private String requestId;
    private AiAssignmentType assignmentType;
    private String recommendedEntityId;
    private String selectedEntityId;
    private BigDecimal recommendationScore;
    private String reason;
    private String modelName;
    private String modelVersion;
    private String inputSnapshot;
    private String outputSnapshot;
    private boolean overriddenByAdmin;
    private LocalDateTime createdAt;
}
