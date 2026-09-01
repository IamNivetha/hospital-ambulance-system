package com.lifeline.lifeline_service.driver.dto;

import com.lifeline.lifeline_service.driver.enums.AssignmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceAssignmentResponse {
    private String assignmentId;
    private String ambulanceId;
    private String driverId;
    private LocalDateTime assignedAt;
    private LocalDateTime releasedAt;
    private AssignmentStatus assignmentStatus;
    private String releaseReason;
}
