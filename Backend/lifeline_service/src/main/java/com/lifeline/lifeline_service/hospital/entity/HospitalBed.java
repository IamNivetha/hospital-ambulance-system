package com.lifeline.lifeline_service.hospital.entity;

import com.lifeline.lifeline_service.hospital.enums.WardType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Source of truth for ward CAPACITY. organization_id + ward_type are treated as
 * immutable after creation - the DB trigger trg_hospitalbeds_bu_guard enforces this,
 * and organizationId/wardType are mapped updatable=false here to match that intent
 * at the JPA layer too (attempting to change them will just be silently ignored on
 * save rather than sent to the DB, so the trigger should never actually fire from
 * this codebase - but it stays as the DB-level backstop).
 *
 * Every insert/update here is mirrored into hospital_bed_availability.total_beds
 * automatically by triggers trg_hospitalbeds_ai / trg_hospitalbeds_au - this service
 * does NOT touch hospital_bed_availability directly, see HospitalBedAvailabilityService.
 */
@Entity
@Table(name = "hospital_beds")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalBed {

    @Id
    @Column(name = "hospital_bed_id", columnDefinition = "CHAR(36)", updatable = false)
    private String hospitalBedId;

    @Column(name = "organization_id", nullable = false, columnDefinition = "CHAR(36)", updatable = false)
    private String organizationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "ward_type", nullable = false, updatable = false)
    private WardType wardType;

    @Column(name = "ward_name", length = 150)
    private String wardName;

    @Column(name = "general_beds", nullable = false)
    @Builder.Default
    private Integer generalBeds = 0;

    @Column(name = "private_beds", nullable = false)
    @Builder.Default
    private Integer privateBeds = 0;

    @Column(name = "deluxe_beds", nullable = false)
    @Builder.Default
    private Integer deluxeBeds = 0;

    @Column(name = "semi_private_beds", nullable = false)
    @Builder.Default
    private Integer semiPrivateBeds = 0;

    @Column(name = "vip_beds", nullable = false)
    @Builder.Default
    private Integer vipBeds = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void ensureId() {
        if (hospitalBedId == null) {
            hospitalBedId = UUID.randomUUID().toString();
        }
    }

    @Transient
    public int totalBeds() {
        return generalBeds + privateBeds + deluxeBeds + semiPrivateBeds + vipBeds;
    }
}
