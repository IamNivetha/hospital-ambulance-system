package com.lifeline.lifeline_service.emergency.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "emergency_status_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyStatusHistory {

    @Id
    @Column(name = "history_id", columnDefinition = "CHAR(36)", updatable = false)
    private String historyId;

    @Column(name = "request_id", nullable = false, columnDefinition = "CHAR(36)")
    private String requestId;

    @Column(name = "old_status", length = 50)
    private String oldStatus;

    @Column(name = "new_status", nullable = false, length = 50)
    private String newStatus;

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
