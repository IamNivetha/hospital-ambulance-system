package com.lifeline.auth_service.policy.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "privacy_policies")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrivacyPolicy {

    @Id
    @Column(name = "policy_id", columnDefinition = "CHAR(36)")
    private String policyId;

    @Column(name = "version", nullable = false, unique = true, length = 20)
    private String version;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Lob
    @Column(name = "content", nullable = false)
    private String content;

    @Column(name = "effective_from", nullable = false)
    private LocalDateTime effectiveFrom;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void ensureId() {
        if (policyId == null) {
            policyId = java.util.UUID.randomUUID().toString();
        }
    }
}
