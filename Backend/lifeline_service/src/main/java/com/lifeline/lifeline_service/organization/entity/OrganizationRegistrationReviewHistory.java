package com.lifeline.lifeline_service.organization.entity;

import com.lifeline.lifeline_service.organization.enums.ReviewAction;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "organization_registration_review_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationRegistrationReviewHistory {

    @Id
    @Column(name = "review_id", columnDefinition = "CHAR(36)", updatable = false)
    private String reviewId;

    @Column(name = "registration_request_id", nullable = false, columnDefinition = "CHAR(36)")
    private String registrationRequestId;

    @Column(name = "reviewed_by", nullable = false)
    private Long reviewedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false)
    private ReviewAction action;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @CreationTimestamp
    @Column(name = "reviewed_at", updatable = false)
    private LocalDateTime reviewedAt;

    @PrePersist
    public void ensureId() {
        if (reviewId == null) {
            reviewId = UUID.randomUUID().toString();
        }
    }
}
