package com.lifeline.lifeline_service.ambulance.entity;

import com.lifeline.lifeline_service.ambulance.enums.AmbulanceStatus;
import com.lifeline.lifeline_service.ambulance.enums.AmbulanceType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ambulances")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ambulance {

    @Id
    @Column(name = "ambulance_id", columnDefinition = "CHAR(36)", updatable = false)
    private String ambulanceId;

    @Column(
            name = "organization_id",
            nullable = false,
            columnDefinition = "CHAR(36)",
            updatable = false
    )
    private String organizationId;

    @Column(name = "registration_number", nullable = false, unique = true, length = 50)
    private String registrationNumber;

    @Column(name = "ambulance_type", nullable = false)
    private AmbulanceType ambulanceType;

    @Column(name = "ambulance_type_other", length = 100)
    private String ambulanceTypeOther;

    @Column(name = "model_make", length = 100)
    private String modelMake;

    @Column(name = "year_of_manufacture")
    private Short yearOfManufacture;

    @Column(name = "insurance_valid_until")
    private LocalDate insuranceValidUntil;

    @Column(name = "fitness_valid_until")
    private LocalDate fitnessValidUntil;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private AmbulanceStatus status = AmbulanceStatus.available;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void ensureId() {
        if (ambulanceId == null) {
            ambulanceId = UUID.randomUUID().toString();
        }
    }
}
