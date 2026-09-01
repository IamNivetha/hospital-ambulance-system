package com.lifeline.lifeline_service.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "settlement_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettlementHistory {

    @Id
    @Column(name = "history_id", columnDefinition = "CHAR(36)", updatable = false)
    private String historyId;

    @Column(name = "settlement_id", nullable = false, columnDefinition = "CHAR(36)")
    private String settlementId;

    @Column(name = "old_status", length = 30)
    private String oldStatus;

    @Column(name = "new_status", nullable = false, length = 30)
    private String newStatus;

    @Column(name = "changed_by")
    private Long changedBy;

    @Column(name = "remarks", length = 500)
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
