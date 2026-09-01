package com.lifeline.lifeline_service.trip.entity;

import com.lifeline.lifeline_service.trip.enums.CancellationReason;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "trip_cancellations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripCancellation {

    @Id
    @Column(name = "cancellation_id", columnDefinition = "CHAR(36)", updatable = false)
    private String cancellationId;

    @Column(name = "trip_id", nullable = false, unique = true, columnDefinition = "CHAR(36)")
    private String tripId;

    @Column(name = "driver_id", nullable = false, columnDefinition = "CHAR(36)")
    private String driverId;

    @Enumerated(EnumType.STRING)
    @Column(name = "reason", nullable = false)
    private CancellationReason reason;

    @Column(name = "reason_detail", columnDefinition = "TEXT")
    private String reasonDetail;

    @Column(name = "notified_patient", nullable = false)
    @Builder.Default
    private Boolean notifiedPatient = true;

    @Column(name = "notified_hospital", nullable = false)
    @Builder.Default
    private Boolean notifiedHospital = true;

    @Column(name = "notified_admin", nullable = false)
    @Builder.Default
    private Boolean notifiedAdmin = true;

    @CreationTimestamp
    @Column(name = "cancelled_at", updatable = false)
    private LocalDateTime cancelledAt;

    @PrePersist
    public void ensureId() {
        if (cancellationId == null) {
            cancellationId = UUID.randomUUID().toString();
        }
    }
}
