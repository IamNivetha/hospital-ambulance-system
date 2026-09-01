package com.lifeline.lifeline_service.ambulance.entity;

import com.lifeline.lifeline_service.ambulance.enums.CoverageType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "ambulance_service_areas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceServiceArea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "service_area_id")
    private Long serviceAreaId;

    @Column(name = "organization_id", nullable = false, unique = true, columnDefinition = "CHAR(36)")
    private String organizationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "coverage_type", nullable = false)
    private CoverageType coverageType;

    @Column(name = "specific_areas", columnDefinition = "JSON")
    private String specificAreas;

    @org.hibernate.annotations.CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @org.hibernate.annotations.UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
