package com.lifeline.lifeline_service.ambulance.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ambulance_status_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceStatusHistory {

    @Id
    @Column(name = "history_id", columnDefinition = "CHAR(36)", updatable = false)
    private String historyId;

    @Column(name = "ambulance_id", nullable = false, columnDefinition = "CHAR(36)")
    private String ambulanceId;

    @Column(name = "old_status")
    private String oldStatus;

    @Column(name = "new_status")
    private String newStatus;

    @Column(name = "changed_by")
    private Long changedBy;

    @org.hibernate.annotations.CreationTimestamp
    @Column(name = "changed_at", updatable = false)
    private LocalDateTime changedAt;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @PrePersist
    public void ensureId() {
        if (historyId == null) {
            historyId = UUID.randomUUID().toString();
        }
    }
}
