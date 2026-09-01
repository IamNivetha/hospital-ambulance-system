package com.lifeline.lifeline_service.driver.entity;

import com.lifeline.lifeline_service.driver.enums.AssignmentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ambulance_driver_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceDriverHistory {

    @Id
    @Column(name = "assignment_id", columnDefinition = "CHAR(36)", updatable = false)
    private String assignmentId;

    @Column(name = "ambulance_id", nullable = false, columnDefinition = "CHAR(36)")
    private String ambulanceId;

    @Column(name = "driver_id", nullable = false, columnDefinition = "CHAR(36)")
    private String driverId;

    @org.hibernate.annotations.CreationTimestamp
    @Column(name = "assigned_at", updatable = false)
    private LocalDateTime assignedAt;

    @Column(name = "released_at")
    private LocalDateTime releasedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "assignment_status", nullable = false)
    private AssignmentStatus assignmentStatus;

    @Column(name = "release_reason")
    private String releaseReason;

    @PrePersist
    public void ensureId() {
        if (assignmentId == null) {
            assignmentId = UUID.randomUUID().toString();
        }
        if (assignmentStatus == null) {
            assignmentStatus = AssignmentStatus.ACTIVE;
        }
    }
}
