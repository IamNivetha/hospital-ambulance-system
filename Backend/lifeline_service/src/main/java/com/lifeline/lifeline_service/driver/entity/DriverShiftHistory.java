package com.lifeline.lifeline_service.driver.entity;

import com.lifeline.lifeline_service.driver.enums.ShiftStatus;
import com.lifeline.lifeline_service.driver.enums.ShiftType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "driver_shift_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverShiftHistory {

    @Id
    @Column(name = "shift_id", columnDefinition = "CHAR(36)", updatable = false)
    private String shiftId;

    @Column(name = "driver_id", nullable = false, columnDefinition = "CHAR(36)")
    private String driverId;

    @Column(name = "ambulance_id", columnDefinition = "CHAR(36)")
    private String ambulanceId;

    @Column(name = "shift_date", nullable = false)
    private LocalDate shiftDate;

    @Column(name = "shift_start_time", nullable = false)
    private LocalDateTime shiftStartTime;

    @Column(name = "shift_end_time")
    private LocalDateTime shiftEndTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "shift_type")
    private ShiftType shiftType;

    @Enumerated(EnumType.STRING)
    @Column(name = "shift_status", nullable = false)
    private ShiftStatus shiftStatus;

    @Column(name = "total_hours", precision = 5, scale = 2)
    private BigDecimal totalHours;

    @org.hibernate.annotations.CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @org.hibernate.annotations.UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void ensureId() {
        if (shiftId == null) {
            shiftId = UUID.randomUUID().toString();
        }
        if (shiftStatus == null) {
            shiftStatus = ShiftStatus.ACTIVE;
        }
        if (shiftDate == null) {
            shiftDate = LocalDate.now();
        }
    }
}
