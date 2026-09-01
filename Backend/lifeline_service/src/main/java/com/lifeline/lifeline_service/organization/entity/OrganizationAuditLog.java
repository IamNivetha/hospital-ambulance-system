package com.lifeline.lifeline_service.organization.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/** Append-only. old_value/new_value stored as raw JSON strings - kept simple; parse on read if a UI needs it. */
@Entity
@Table(name = "organization_audit_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationAuditLog {

    @Id
    @Column(name = "audit_id", columnDefinition = "CHAR(36)", updatable = false)
    private String auditId;

    @Column(name = "organization_id", nullable = false, columnDefinition = "CHAR(36)")
    private String organizationId;

    // Cross-service reference: auth_service_db.app_users.user_id - no FK.
    @Column(name = "performed_by", nullable = false)
    private Long performedBy;

    @Column(name = "action", nullable = false, length = 100)
    private String action;

    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;

    @Column(name = "entity_id", nullable = false, length = 50)
    private String entityId;

    @Column(name = "old_value", columnDefinition = "JSON")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "JSON")
    private String newValue;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @org.hibernate.annotations.CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void ensureId() {
        if (auditId == null) {
            auditId = UUID.randomUUID().toString();
        }
    }
}
