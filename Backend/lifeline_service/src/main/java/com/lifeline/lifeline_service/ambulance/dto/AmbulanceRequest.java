package com.lifeline.lifeline_service.ambulance.dto;

import com.lifeline.lifeline_service.ambulance.enums.AmbulanceType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AmbulanceRequest {

    @NotBlank(message = "Registration number is required")
    @Size(max = 50, message = "Registration number must not exceed 50 characters")
    private String registrationNumber;

    @NotNull(message = "Ambulance type is required")
    private AmbulanceType ambulanceType;

    @Size(max = 100, message = "Other ambulance type details must not exceed 100 characters")
    private String ambulanceTypeOther;

    @Size(max = 100, message = "Model make must not exceed 100 characters")
    private String modelMake;

    @Min(value = 1900, message = "Year of manufacture must be after 1900")
    @Max(value = 2100, message = "Year of manufacture must be before 2100")
    private Short yearOfManufacture;

    private LocalDate insuranceValidUntil;

    private LocalDate fitnessValidUntil;
}
