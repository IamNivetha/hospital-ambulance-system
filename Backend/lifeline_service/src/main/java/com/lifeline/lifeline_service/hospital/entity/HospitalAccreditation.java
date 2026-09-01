package com.lifeline.lifeline_service.hospital.entity;

import com.lifeline.lifeline_service.hospital.enums.AccreditationType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "hospital_accreditations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalAccreditation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "accreditation_id", updatable = false)
    private Long accreditationId;

    @Column(
            name = "organization_id",
            nullable = false,
            columnDefinition = "CHAR(36)",
            updatable = false
    )
    private String organizationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "accreditation_type", nullable = false)
    private AccreditationType accreditationType;

    @Column(name = "other_name", length = 150)
    private String otherName;

    @Column(name = "certificate_number", length = 100)
    private String certificateNumber;

    @Column(name = "valid_from")
    private LocalDate validFrom;

    @Column(name = "valid_until")
    private LocalDate validUntil;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
