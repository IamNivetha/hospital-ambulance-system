package com.lifeline.lifeline_service.emergency.entity;

import com.lifeline.lifeline_service.emergency.enums.AiAssignmentType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ai_assignment_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiAssignmentLog {

    @Id
    @Column(name = "ai_log_id", columnDefinition = "CHAR(36)", updatable = false)
    private String aiLogId;

    @Column(name = "request_id", nullable = false, columnDefinition = "CHAR(36)")
    private String requestId;

    @Enumerated(EnumType.STRING)
    @Column(name = "assignment_type", nullable = false)
    private AiAssignmentType assignmentType;

    @Column(name = "recommended_entity_id", length = 36)
    private String recommendedEntityId;

    @Column(name = "selected_entity_id", length = 36)
    private String selectedEntityId;

    @Column(name = "recommendation_score", precision = 8, scale = 4)
    private BigDecimal recommendationScore;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "model_name", length = 100)
    private String modelName;

    @Column(name = "model_version", length = 50)
    private String modelVersion;

    @Column(name = "input_snapshot", columnDefinition = "JSON")
    private String inputSnapshot;

    @Column(name = "output_snapshot", columnDefinition = "JSON")
    private String outputSnapshot;

    @Column(name = "overridden_by_admin", nullable = false)
    private boolean overriddenByAdmin;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void ensureId() {
        if (aiLogId == null) {
            aiLogId = UUID.randomUUID().toString();
        }
    }
}
