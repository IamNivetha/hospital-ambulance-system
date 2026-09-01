package com.lifeline.lifeline_service.driver.mapper;

import com.lifeline.lifeline_service.driver.dto.AmbulanceAssignmentResponse;
import com.lifeline.lifeline_service.driver.dto.DriverOfflineResponse;
import com.lifeline.lifeline_service.driver.dto.ShiftResponse;
import com.lifeline.lifeline_service.driver.entity.AmbulanceDriverHistory;
import com.lifeline.lifeline_service.driver.entity.DriverOfflineLog;
import com.lifeline.lifeline_service.driver.entity.DriverShiftHistory;
import org.springframework.stereotype.Component;

@Component
public class ShiftMapper {

    public AmbulanceAssignmentResponse toResponse(AmbulanceDriverHistory entity) {
        if (entity == null) return null;
        return AmbulanceAssignmentResponse.builder()
                .assignmentId(entity.getAssignmentId())
                .ambulanceId(entity.getAmbulanceId())
                .driverId(entity.getDriverId())
                .assignedAt(entity.getAssignedAt())
                .releasedAt(entity.getReleasedAt())
                .assignmentStatus(entity.getAssignmentStatus())
                .releaseReason(entity.getReleaseReason())
                .build();
    }

    public ShiftResponse toResponse(DriverShiftHistory entity) {
        if (entity == null) return null;
        return ShiftResponse.builder()
                .shiftId(entity.getShiftId())
                .driverId(entity.getDriverId())
                .ambulanceId(entity.getAmbulanceId())
                .shiftDate(entity.getShiftDate())
                .shiftStartTime(entity.getShiftStartTime())
                .shiftEndTime(entity.getShiftEndTime())
                .shiftType(entity.getShiftType())
                .shiftStatus(entity.getShiftStatus())
                .totalHours(entity.getTotalHours())
                .build();
    }

    public DriverOfflineResponse toResponse(DriverOfflineLog entity) {
        if (entity == null) return null;
        return DriverOfflineResponse.builder()
                .id(entity.getId())
                .driverId(entity.getDriverId())
                .reason(entity.getReason())
                .reasonDetail(entity.getReasonDetail())
                .wentOfflineAt(entity.getWentOfflineAt())
                .cameOnlineAt(entity.getCameOnlineAt())
                .build();
    }
}
