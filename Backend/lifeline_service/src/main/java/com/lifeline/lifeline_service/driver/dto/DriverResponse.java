package com.lifeline.lifeline_service.driver.dto;

import com.lifeline.lifeline_service.driver.enums.DriverRegistrationStatus;
import com.lifeline.lifeline_service.driver.enums.DriverStatus;
import com.lifeline.lifeline_service.driver.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverResponse {
    private String driverId;
    private Long userId;
    private String organizationId;
    private String name;
    private LocalDate dateOfBirth;
    private String aadharLast4;
    private String phone;
    private String email;
    private Gender gender;
    private String bloodGroup;
    private String profilePhotoUrl;
    private String ambulanceType;
    private BigDecimal totalDrivingExperienceYears;
    private BigDecimal ambulanceDrivingExperienceYears;
    private boolean emergencyMedicalTraining;
    private boolean firstAidCertified;
    private String panNumber;
    private DriverRegistrationStatus registrationStatus;
    private DriverStatus status;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime appRegisteredAt;
}
