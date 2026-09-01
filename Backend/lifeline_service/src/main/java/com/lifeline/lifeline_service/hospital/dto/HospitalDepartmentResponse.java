package com.lifeline.lifeline_service.hospital.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class HospitalDepartmentResponse {

    private String departmentId;

    private String organizationId;

    private String departmentName;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}