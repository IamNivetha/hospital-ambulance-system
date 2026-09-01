package com.lifeline.lifeline_service.driver.entity;

import com.lifeline.lifeline_service.driver.enums.LicenseVerificationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "driver_licenses")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverLicense {

    @Id
    @Column(name = "license_id", columnDefinition = "CHAR(36)", updatable = false)
    private String licenseId;

    @Column(name = "driver_id", nullable = false, columnDefinition = "CHAR(36)")
    private String driverId;

    @Column(name = "license_number", nullable = false, unique = true, length = 50)
    private String licenseNumber;

    @Column(name = "vehicle_class", length = 20)
    private String vehicleClass;

    @Column(name = "issue_date")
    private LocalDate issueDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "issuing_authority", length = 100)
    private String issuingAuthority;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    private LicenseVerificationStatus verificationStatus;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void ensureId() {
        if (licenseId == null) {
            licenseId = UUID.randomUUID().toString();
        }
        if (verificationStatus == null) {
            verificationStatus = LicenseVerificationStatus.PENDING;
        }
    }
}
