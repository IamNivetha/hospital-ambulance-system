package com.lifeline.lifeline_service.medical.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "patient_medical_information")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientMedicalInformation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "medical_info_id")
    private Long medicalInfoId;

    @Column(name = "patient_id", nullable = false, unique = true)
    private Long patientId;

    @Column(name = "blood_group", length = 5)
    private String bloodGroup;

    @Column(name = "allergies", length = 255)
    private String allergies;

    @Column(name = "chronic_conditions", length = 255)
    private String chronicConditions;

    @Column(name = "medications", length = 255)
    private String medications;

    @Column(name = "insurance", length = 100)
    private String insurance;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "share_with_hospital", nullable = false)
    @Builder.Default
    private Boolean shareWithHospital = true;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
