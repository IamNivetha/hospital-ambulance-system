package com.lifeline.lifeline_service.emergency.dto;

import com.lifeline.lifeline_service.emergency.enums.AiAssignmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiAssignmentLogRequest {

    @NotBlank(message = "Request ID is required")
    private String requestId;

    @NotNull(message = "Assignment type is required")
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
}
