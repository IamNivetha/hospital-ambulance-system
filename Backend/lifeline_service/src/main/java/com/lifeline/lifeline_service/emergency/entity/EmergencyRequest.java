package com.lifeline.lifeline_service.emergency.entity;

import com.lifeline.lifeline_service.emergency.enums.EmergencySeverity;
import com.lifeline.lifeline_service.emergency.enums.EmergencyStatus;
import com.lifeline.lifeline_service.emergency.enums.RequesterType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Maps emergency_requests table.
 *
 * NOTE: pickup_point (POINT GENERATED ALWAYS AS ... STORED) is deliberately
 * NOT mapped here. MySQL computes it from pickup_lat/pickup_lng automatically.
 */
@Entity
@Table(name = "emergency_requests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyRequest {

    @Id
    @Column(name = "request_id", columnDefinition = "CHAR(36)", updatable = false)
    private String requestId;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "requested_by_user_id")
    private Long requestedByUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "requester_type", nullable = false)
    private RequesterType requesterType;

    @Column(name = "requester_name", length = 150)
    private String requesterName;

    @Column(name = "requester_phone", length = 20)
    private String requesterPhone;

    @Column(name = "emergency_type", nullable = false, length = 100)
    private String emergencyType;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false)
    private EmergencySeverity severity;

    @Column(name = "patient_age_at_request")
    private Short patientAgeAtRequest;

    @Column(name = "is_conscious")
    private Boolean isConscious;

    @Column(name = "needs_oxygen")
    private Boolean needsOxygen;

    @Column(name = "symptoms", columnDefinition = "TEXT")
    private String symptoms;

    @Column(name = "pickup_address", nullable = false, length = 300)
    private String pickupAddress;

    @Column(name = "pickup_lat", nullable = false, precision = 10, scale = 6)
    private BigDecimal pickupLat;

    @Column(name = "pickup_lng", nullable = false, precision = 11, scale = 6)
    private BigDecimal pickupLng;

    // pickup_point (GENERATED ALWAYS) is deliberately NOT mapped

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private EmergencyStatus status = EmergencyStatus.pending;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void ensureId() {
        if (requestId == null) {
            requestId = UUID.randomUUID().toString();
        }
    }
}
