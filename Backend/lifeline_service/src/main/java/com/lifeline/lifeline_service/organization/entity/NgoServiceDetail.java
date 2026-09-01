package com.lifeline.lifeline_service.organization.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "ngo_service_details")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NgoServiceDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ngo_service_id")
    private Long ngoServiceId;

    @Column(name = "organization_id", nullable = false, length = 36, unique = true)
    private String organizationId;

    @Column(name = "focus_areas", columnDefinition = "JSON")
    private String focusAreas;

    @Column(name = "beneficiaries", columnDefinition = "JSON")
    private String beneficiaries;

    @Column(name = "service_area", length = 30)
    private String serviceArea;

    @Column(name = "specific_areas", columnDefinition = "JSON")
    private String specificAreas;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
