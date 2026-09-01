package com.lifeline.lifeline_service.organization.entity;

import com.lifeline.lifeline_service.organization.enums.ApprovalAction;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/** Append-only audit trail - written automatically by OrganizationService#approve/reject, never edited directly. */
@Entity
@Table(name = "organization_approval_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationApprovalHistory {

    @Id
    @Column(name = "approval_id", columnDefinition = "CHAR(36)", updatable = false)
    private String approvalId;

    @Column(name = "organization_id", nullable = false, columnDefinition = "CHAR(36)")
    private String organizationId;

    // Cross-service reference: auth_service_db.app_users.user_id (the SYSTEM_ADMIN who acted) - no FK.
    @Column(name = "approved_by")
    private Long approvedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false)
    private ApprovalAction action;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @org.hibernate.annotations.CreationTimestamp
    @Column(name = "action_at", updatable = false)
    private LocalDateTime actionAt;

    @PrePersist
    public void ensureId() {
        if (approvalId == null) {
            approvalId = UUID.randomUUID().toString();
        }
    }
}
