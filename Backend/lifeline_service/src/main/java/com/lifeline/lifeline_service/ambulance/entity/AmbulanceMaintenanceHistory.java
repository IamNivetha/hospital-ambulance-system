package com.lifeline.lifeline_service.ambulance.entity;

import com.lifeline.lifeline_service.ambulance.enums.MaintenanceStatus;
import com.lifeline.lifeline_service.ambulance.enums.MaintenanceType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ambulance_maintenance_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulanceMaintenanceHistory {

    @Id
    @Column(name = "maintenance_id", columnDefinition = "CHAR(36)", updatable = false)
    private String maintenanceId;

    @Column(name = "ambulance_id", nullable = false, columnDefinition = "CHAR(36)")
    private String ambulanceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "maintenance_type", nullable = false)
    private MaintenanceType maintenanceType;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "maintenance_date", nullable = false)
    private LocalDate maintenanceDate;

    @Column(name = "cost", precision = 12, scale = 2)
    private BigDecimal cost;

    @Column(name = "next_maintenance_date")
    private LocalDate nextMaintenanceDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private MaintenanceStatus status;

    @Column(name = "performed_by", length = 150)
    private String performedBy;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "created_by")
    private Long createdBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void ensureId() {
        if (maintenanceId == null) {
            maintenanceId = UUID.randomUUID().toString();
        }
        if (status == null) {
            status = MaintenanceStatus.COMPLETED;
        }
    }
}
