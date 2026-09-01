package com.lifeline.lifeline_service.hospital.entity;

import com.lifeline.lifeline_service.hospital.enums.WardType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * READ-ONLY from this codebase. Rows here are created/kept in sync by DB triggers
 * whenever hospital_beds changes (see HospitalBed's javadoc). occupied_count /
 * reserved_count / locked_count will be written later by the trip / bed-reservation
 * module (bed_reservations table), not here - so there is no save()-capable service
 * method for this entity, only find methods. available_count is itself a MySQL
 * GENERATED STORED column - not writable, mapped with insertable/updatable=false.
 */
@Entity
@Table(name = "hospital_bed_availability")
@Data
@NoArgsConstructor
public class HospitalBedAvailability {

    @Id
    @Column(name = "availability_id", columnDefinition = "CHAR(36)")
    private String availabilityId;

    @Column(name = "organization_id", columnDefinition = "CHAR(36)")
    private String organizationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "ward_type")
    private WardType wardType;

    @Column(name = "total_beds")
    private Integer totalBeds;

    @Column(name = "occupied_count")
    private Integer occupiedCount;

    @Column(name = "reserved_count")
    private Integer reservedCount;

    @Column(name = "locked_count")
    private Integer lockedCount;

    @Column(name = "available_count", insertable = false, updatable = false)
    private Integer availableCount;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
