package com.lifeline.lifeline_service.trip.entity;

import com.lifeline.lifeline_service.trip.enums.ChangedByRole;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "trip_status_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripStatusHistory {

    @Id
    @Column(name = "history_id", columnDefinition = "CHAR(36)", updatable = false)
    private String historyId;

    @Column(name = "trip_id", nullable = false, columnDefinition = "CHAR(36)")
    private String tripId;

    @Column(name = "old_status", length = 50)
    private String oldStatus;

    @Column(name = "new_status", nullable = false, length = 50)
    private String newStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "changed_by_role", nullable = false)
    private ChangedByRole changedByRole;

    @Column(name = "changed_by_id", length = 36)
    private String changedById;

    @Column(name = "remarks", length = 255)
    private String remarks;

    @CreationTimestamp
    @Column(name = "changed_at", updatable = false)
    private LocalDateTime changedAt;

    @PrePersist
    public void ensureId() {
        if (historyId == null) {
            historyId = UUID.randomUUID().toString();
        }
    }
}
