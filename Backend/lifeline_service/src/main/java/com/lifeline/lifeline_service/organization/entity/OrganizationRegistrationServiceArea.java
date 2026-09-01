package com.lifeline.lifeline_service.organization.entity;

import com.lifeline.lifeline_service.ambulance.enums.CoverageType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "organization_registration_service_areas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationRegistrationServiceArea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "service_area_id")
    private Long serviceAreaId;

    @Column(name = "registration_request_id", nullable = false, unique = true, columnDefinition = "CHAR(36)")
    private String registrationRequestId;

    @Enumerated(EnumType.STRING)
    @Column(name = "coverage_type", nullable = false)
    private CoverageType coverageType;

    @Column(name = "specific_areas", columnDefinition = "JSON")
    private String specificAreas;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
