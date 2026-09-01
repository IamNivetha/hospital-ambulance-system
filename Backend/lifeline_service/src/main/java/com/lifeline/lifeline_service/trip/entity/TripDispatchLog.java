package com.lifeline.lifeline_service.trip.entity;

import com.lifeline.lifeline_service.trip.converter.DispatchReasonChipConverter;
import com.lifeline.lifeline_service.trip.enums.DispatchEventType;
import com.lifeline.lifeline_service.trip.enums.DispatchReasonChip;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "trip_dispatch_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripDispatchLog {

    @Id
    @Column(name = "dispatch_log_id", columnDefinition = "CHAR(36)", updatable = false)
    private String dispatchLogId;

    @Column(name = "trip_id", nullable = false, columnDefinition = "CHAR(36)")
    private String tripId;

    @Column(name = "driver_id", nullable = false, columnDefinition = "CHAR(36)")
    private String driverId;

    @Column(name = "attempt_number", nullable = false)
    private Byte attemptNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private DispatchEventType eventType;

    /** reason_chip has spaces in DB ENUM values — handled by converter */
    @Column(name = "reason_chip")
    @Convert(converter = DispatchReasonChipConverter.class)
    private DispatchReasonChip reasonChip;

    @Column(name = "reason_detail", columnDefinition = "TEXT")
    private String reasonDetail;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void ensureId() {
        if (dispatchLogId == null) {
            dispatchLogId = UUID.randomUUID().toString();
        }
    }
}
