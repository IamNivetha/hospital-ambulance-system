package com.lifeline.lifeline_service.trip.entity;

import com.lifeline.lifeline_service.hospital.enums.WardType;
import com.lifeline.lifeline_service.trip.enums.BedReservationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Maps bed_reservations table.
 *
 * NOTE: active_lock_key is a VIRTUAL GENERATED column:
 *   CASE WHEN status = 'locked' THEN trip_id ELSE NULL END
 * It is deliberately NOT mapped here — MySQL computes it automatically
 * and any attempt to write it would cause a DB error.
 */
@Entity
@Table(name = "bed_reservations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BedReservation {

    @Id
    @Column(name = "reservation_id", columnDefinition = "CHAR(36)", updatable = false)
    private String reservationId;

    @Column(name = "trip_id", nullable = false, columnDefinition = "CHAR(36)")
    private String tripId;

    @Column(name = "organization_id", nullable = false, columnDefinition = "CHAR(36)")
    private String organizationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "ward_type", nullable = false)
    private WardType wardType;

    // active_lock_key (VIRTUAL GENERATED) is deliberately NOT mapped

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private BedReservationStatus status = BedReservationStatus.locked;

    @CreationTimestamp
    @Column(name = "locked_at", updatable = false)
    private LocalDateTime lockedAt;

    @Column(name = "released_at")
    private LocalDateTime releasedAt;

    @Column(name = "release_reason", length = 255)
    private String releaseReason;

    @PrePersist
    public void ensureId() {
        if (reservationId == null) {
            reservationId = UUID.randomUUID().toString();
        }
    }
}
