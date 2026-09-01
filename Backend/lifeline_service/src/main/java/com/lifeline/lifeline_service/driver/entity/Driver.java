package com.lifeline.lifeline_service.driver.entity;

import com.lifeline.lifeline_service.driver.enums.DriverRegistrationStatus;
import com.lifeline.lifeline_service.driver.enums.DriverStatus;
import com.lifeline.lifeline_service.driver.enums.Gender;
import com.lifeline.lifeline_service.driver.enums.DriverEmploymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "drivers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Driver {

    @Id
    @Column(name = "driver_id", columnDefinition = "CHAR(36)", updatable = false)
    private String driverId;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "organization_id", nullable = false, columnDefinition = "CHAR(36)")
    private String organizationId;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "aadhar_hash", nullable = false, length = 64)
    private String aadharHash;

    @Column(name = "aadhar_last4", nullable = false, length = 4)
    private String aadharLast4;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "email", length = 150)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender")
    private Gender gender;

    @Column(name = "blood_group", length = 5)
    private String bloodGroup;

    @Column(name = "profile_photo_url", length = 300)
    private String profilePhotoUrl;

    @Column(name = "ambulance_type", length = 20)
    private String ambulanceType;

    @Column(name = "total_driving_experience_years", precision = 4, scale = 1)
    private BigDecimal totalDrivingExperienceYears;

    @Column(name = "ambulance_driving_experience_years", precision = 4, scale = 1)
    private BigDecimal ambulanceDrivingExperienceYears;

    @Column(name = "emergency_medical_training", nullable = false)
    private boolean emergencyMedicalTraining;

    @Column(name = "first_aid_certified", nullable = false)
    private boolean firstAidCertified;

    @Column(name = "pan_number", length = 100)
    private String panNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "registration_status", nullable = false)
    private DriverRegistrationStatus registrationStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DriverStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_status", nullable = false)
    private DriverEmploymentStatus employmentStatus;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @org.hibernate.annotations.CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "app_registered_at")
    private LocalDateTime appRegisteredAt;

    @org.hibernate.annotations.UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void ensureId() {
        if (driverId == null) {
            driverId = UUID.randomUUID().toString();
        }
        if (registrationStatus == null) {
            registrationStatus = DriverRegistrationStatus.PENDING;
        }
        if (status == null) {
            status = DriverStatus.OFFLINE;
        }
        if (employmentStatus == null) {
            employmentStatus = DriverEmploymentStatus.ACTIVE;
        }
    }
}
