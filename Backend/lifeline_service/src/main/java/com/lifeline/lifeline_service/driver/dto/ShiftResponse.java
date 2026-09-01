package com.lifeline.lifeline_service.driver.dto;

import com.lifeline.lifeline_service.driver.enums.ShiftStatus;
import com.lifeline.lifeline_service.driver.enums.ShiftType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftResponse {
    private String shiftId;
    private String driverId;
    private String ambulanceId;
    private LocalDate shiftDate;
    private LocalDateTime shiftStartTime;
    private LocalDateTime shiftEndTime;
    private ShiftType shiftType;
    private ShiftStatus shiftStatus;
    private BigDecimal totalHours;
}
