package com.lifeline.lifeline_service.ambulance.dto;

import com.lifeline.lifeline_service.ambulance.enums.AmbulanceStatus;
import com.lifeline.lifeline_service.ambulance.enums.AmbulanceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceResponse {

    private String ambulanceId;
    private String organizationId;
    private String registrationNumber;
    private AmbulanceType ambulanceType;
    private String ambulanceTypeOther;
    private String modelMake;
    private Short yearOfManufacture;
    private LocalDate insuranceValidUntil;
    private LocalDate fitnessValidUntil;
    private AmbulanceStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
