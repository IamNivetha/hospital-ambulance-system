package com.lifeline.lifeline_service.hospital.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
public class HospitalOperatingHoursResponse {

    private String operatingHoursId;

    private String organizationId;

    private String departmentType;

    private Boolean is24Hours;

    private LocalTime fromTime;

    private LocalTime toTime;

    private Boolean monday;

    private Boolean tuesday;

    private Boolean wednesday;

    private Boolean thursday;

    private Boolean friday;

    private Boolean saturday;

    private Boolean sunday;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}