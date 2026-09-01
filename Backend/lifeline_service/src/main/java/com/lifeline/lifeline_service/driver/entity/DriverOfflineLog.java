package com.lifeline.lifeline_service.driver.entity;

import com.lifeline.lifeline_service.driver.converter.OfflineReasonConverter;
import com.lifeline.lifeline_service.driver.enums.OfflineReason;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "driver_offline_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverOfflineLog {

    @Id
    @Column(name = "id", columnDefinition = "CHAR(36)", updatable = false)
    private String id;

    @Column(name = "driver_id", nullable = false, columnDefinition = "CHAR(36)")
    private String driverId;

    @Column(name = "reason", nullable = false)
    @Convert(converter = OfflineReasonConverter.class)
    private OfflineReason reason;

    @Column(name = "reason_detail", columnDefinition = "TEXT")
    private String reasonDetail;

    @org.hibernate.annotations.CreationTimestamp
    @Column(name = "went_offline_at", updatable = false)
    private LocalDateTime wentOfflineAt;

    @Column(name = "came_online_at")
    private LocalDateTime cameOnlineAt;

    @PrePersist
    public void ensureId() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
    }
}
