package com.lifeline.lifeline_service.driver.dto;

import com.lifeline.lifeline_service.driver.enums.LicenseVerificationStatus;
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
public class DriverLicenseResponse {
    private String licenseId;
    private String driverId;
    private String licenseNumber;
    private String vehicleClass;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private String issuingAuthority;
    private LicenseVerificationStatus verificationStatus;
    private LocalDateTime createdAt;
}
