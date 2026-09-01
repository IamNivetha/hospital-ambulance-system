package com.lifeline.lifeline_service.driver.dto;

import com.lifeline.lifeline_service.driver.enums.Gender;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverRequest {

    @NotBlank(message = "Organization ID is required")
    private String organizationId;

    @NotBlank(message = "Name is required")
    @Size(max = 150, message = "Name must not exceed 150 characters")
    private String name;

    private LocalDate dateOfBirth;

    @NotBlank(message = "Aadhar number is required")
    @Size(min = 12, max = 12, message = "Aadhar number must be exactly 12 digits")
    @Pattern(regexp = "^[0-9]{12}$", message = "Aadhar number must contain only digits")
    private String aadharNumber;

    @NotBlank(message = "Phone number is required")
    @Size(max = 20, message = "Phone must not exceed 20 characters")
    private String phone;

    @Email(message = "Invalid email format")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String email;

    private Gender gender;

    @Size(max = 5, message = "Blood group must not exceed 5 characters")
    private String bloodGroup;

    @Size(max = 300, message = "Profile photo URL must not exceed 300 characters")
    private String profilePhotoUrl;

    @Size(max = 20, message = "Ambulance type preference must not exceed 20 characters")
    private String ambulanceType;

    @Min(value = 0, message = "Total driving experience cannot be negative")
    private BigDecimal totalDrivingExperienceYears;

    @Min(value = 0, message = "Ambulance driving experience cannot be negative")
    private BigDecimal ambulanceDrivingExperienceYears;

    private Boolean emergencyMedicalTraining;

    private Boolean firstAidCertified;

    @Size(max = 100, message = "PAN number must not exceed 100 characters")
    private String panNumber;
}
