package com.lifeline.lifeline_service.driver.entity;

import com.lifeline.lifeline_service.driver.enums.DriverApprovalAction;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "driver_approval_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverApprovalHistory {

    @Id
    @Column(name = "approval_id", columnDefinition = "CHAR(36)", updatable = false)
    private String approvalId;

    @Column(name = "driver_id", nullable = false, columnDefinition = "CHAR(36)")
    private String driverId;

    @Column(name = "approved_by")
    private Long approvedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false)
    private DriverApprovalAction action;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @CreationTimestamp
    @Column(name = "action_at", updatable = false)
    private LocalDateTime actionAt;

    @PrePersist
    public void ensureId() {
        if (approvalId == null) {
            approvalId = UUID.randomUUID().toString();
        }
    }
}
