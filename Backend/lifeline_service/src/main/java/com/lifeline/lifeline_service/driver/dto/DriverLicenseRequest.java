package com.lifeline.lifeline_service.driver.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverLicenseRequest {

    @NotBlank(message = "License number is required")
    @Size(max = 50, message = "License number must not exceed 50 characters")
    private String licenseNumber;

    @Size(max = 20, message = "Vehicle class must not exceed 20 characters")
    private String vehicleClass;

    private LocalDate issueDate;

    private LocalDate expiryDate;

    @Size(max = 100, message = "Issuing authority must not exceed 100 characters")
    private String issuingAuthority;
}
