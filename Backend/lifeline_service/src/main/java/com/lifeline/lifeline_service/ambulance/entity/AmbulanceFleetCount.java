package com.lifeline.lifeline_service.ambulance.entity;

import com.lifeline.lifeline_service.ambulance.enums.FleetAmbulanceType;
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
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "ambulance_fleet_counts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceFleetCount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fleet_count_id", updatable = false)
    private Long fleetCountId;

    @Column(
            name = "organization_id",
            nullable = false,
            columnDefinition = "CHAR(36)",
            updatable = false
    )
    private String organizationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "ambulance_type", nullable = false)
    private FleetAmbulanceType ambulanceType;

    @Column(name = "ambulance_type_other", length = 100)
    private String ambulanceTypeOther;

    @Column(name = "fleet_count", nullable = false)
    @Builder.Default
    private Integer fleetCount = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
