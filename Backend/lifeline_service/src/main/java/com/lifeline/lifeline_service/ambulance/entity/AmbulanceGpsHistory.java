package com.lifeline.lifeline_service.ambulance.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Maps ambulance_gps_history table.
 * gps_id is BIGINT AUTO_INCREMENT - mapped as Long.
 * recorded_at is NOT NULL in DB - must be explicitly set before saving.
 */
@Entity
@Table(name = "ambulance_gps_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceGpsHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "gps_id")
    private Long gpsId;

    @Column(name = "ambulance_id", nullable = false, columnDefinition = "CHAR(36)")
    private String ambulanceId;

    @Column(name = "latitude", nullable = false, precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name = "speed", precision = 5, scale = 2)
    private BigDecimal speed;

    @Column(name = "direction", precision = 5, scale = 2)
    private BigDecimal direction;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;
}
