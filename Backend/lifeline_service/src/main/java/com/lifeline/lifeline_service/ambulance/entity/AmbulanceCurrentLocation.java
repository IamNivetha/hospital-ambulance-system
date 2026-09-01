package com.lifeline.lifeline_service.ambulance.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Maps ambulance_current_location table.
 *
 * NOTE: geo_point (POINT GENERATED ALWAYS AS ... STORED) is deliberately NOT
 * mapped here. MySQL computes it automatically from latitude/longitude on every
 * insert/update. Mapping it as a JPA column would cause Hibernate to write to
 * a generated column, which MySQL rejects.
 *
 * ambulance_id is both the PK and FK to ambulances.ambulance_id.
 * updated_at uses ON UPDATE CURRENT_TIMESTAMP in DB - mirrored via @UpdateTimestamp.
 */
@Entity
@Table(name = "ambulance_current_location")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceCurrentLocation {

    @Id
    @Column(name = "ambulance_id", columnDefinition = "CHAR(36)")
    private String ambulanceId;

    @Column(name = "latitude", nullable = false, precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 11, scale = 8)
    private BigDecimal longitude;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
