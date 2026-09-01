package com.lifeline.lifeline_service.hospital.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "hospital_operating_hours")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalOperatingHours {

    @Id
    @Column(
            name = "operating_hours_id",
            columnDefinition = "CHAR(36)",
            updatable = false
    )
    private String operatingHoursId;

    @Column(
            name = "organization_id",
            nullable = false,
            columnDefinition = "CHAR(36)",
            updatable = false
    )
    private String organizationId;

    @Column(
            name = "department_type",
            nullable = false,
            length = 100
    )
    private String departmentType;

    @Column(name = "is_24_hours", nullable = false)
    @Builder.Default
    private Boolean is24Hours = false;

    @Column(name = "from_time")
    private LocalTime fromTime;

    @Column(name = "to_time")
    private LocalTime toTime;

    @Column(name = "monday", nullable = false)
    @Builder.Default
    private Boolean monday = false;

    @Column(name = "tuesday", nullable = false)
    @Builder.Default
    private Boolean tuesday = false;

    @Column(name = "wednesday", nullable = false)
    @Builder.Default
    private Boolean wednesday = false;

    @Column(name = "thursday", nullable = false)
    @Builder.Default
    private Boolean thursday = false;

    @Column(name = "friday", nullable = false)
    @Builder.Default
    private Boolean friday = false;

    @Column(name = "saturday", nullable = false)
    @Builder.Default
    private Boolean saturday = false;

    @Column(name = "sunday", nullable = false)
    @Builder.Default
    private Boolean sunday = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void ensureId() {
        if (operatingHoursId == null) {
            operatingHoursId = UUID.randomUUID().toString();
        }
    }
}