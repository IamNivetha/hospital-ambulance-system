package com.lifeline.lifeline_service.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalTime;

@Data
public class HospitalOperatingHoursRequest {

    @NotBlank(message = "Department type is required")
    @Size(
            max = 100,
            message = "Department type must not exceed 100 characters"
    )
    private String departmentType;

    @NotNull(message = "is24Hours is required")
    private Boolean is24Hours;

    private LocalTime fromTime;

    private LocalTime toTime;

    @NotNull(message = "monday is required")
    private Boolean monday;

    @NotNull(message = "tuesday is required")
    private Boolean tuesday;

    @NotNull(message = "wednesday is required")
    private Boolean wednesday;

    @NotNull(message = "thursday is required")
    private Boolean thursday;

    @NotNull(message = "friday is required")
    private Boolean friday;

    @NotNull(message = "saturday is required")
    private Boolean saturday;

    @NotNull(message = "sunday is required")
    private Boolean sunday;
}