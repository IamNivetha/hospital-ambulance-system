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
import java.util.UUID;

@Entity
@Table(name = "hospital_departments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalDepartment {

    @Id
    @Column(
            name = "department_id",
            columnDefinition = "CHAR(36)",
            nullable = false,
            updatable = false
    )
    private String departmentId;

    @Column(
            name = "organization_id",
            columnDefinition = "CHAR(36)",
            nullable = false,
            updatable = false
    )
    private String organizationId;

    @Column(
            name = "department_name",
            nullable = false,
            length = 100
    )
    private String departmentName;

    @Column(
            name = "description",
            columnDefinition = "TEXT"
    )
    private String description;

    @CreationTimestamp
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(
            name = "updated_at",
            nullable = false
    )
    private LocalDateTime updatedAt;

    @PrePersist
    public void ensureId() {
        if (departmentId == null || departmentId.isBlank()) {
            departmentId = UUID.randomUUID().toString();
        }
    }
}