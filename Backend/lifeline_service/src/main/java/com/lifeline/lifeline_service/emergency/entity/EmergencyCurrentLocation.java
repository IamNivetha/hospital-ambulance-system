package com.lifeline.lifeline_service.emergency.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "emergency_current_location")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyCurrentLocation {

    @Id
    @Column(name = "request_id", columnDefinition = "CHAR(36)", updatable = false)
    private String requestId;

    @Column(name = "latitude", nullable = false, precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 11, scale = 8)
    private BigDecimal longitude;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
