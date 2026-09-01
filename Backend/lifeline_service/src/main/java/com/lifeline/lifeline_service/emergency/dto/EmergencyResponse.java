package com.lifeline.lifeline_service.emergency.dto;

import com.lifeline.lifeline_service.emergency.enums.EmergencySeverity;
import com.lifeline.lifeline_service.emergency.enums.EmergencyStatus;
import com.lifeline.lifeline_service.emergency.enums.RequesterType;
import com.lifeline.lifeline_service.trip.enums.AmbulanceAssignmentStatus;
import com.lifeline.lifeline_service.trip.enums.HospitalAssignmentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyResponse {
    private String requestId;
    private Long patientId;
    private Long requestedByUserId;
    private RequesterType requesterType;
    private String requesterName;
    private String requesterPhone;
    private String emergencyType;
    private EmergencySeverity severity;
    private Short patientAgeAtRequest;
    private Boolean isConscious;
    private Boolean needsOxygen;
    private String symptoms;
    private String pickupAddress;
    private BigDecimal pickupLat;
    private BigDecimal pickupLng;
    private EmergencyStatus status;
    private String tripId;
    private String ticketCode;
    private String emergencyRequestId;
    private AmbulanceAssignmentStatus ambulanceAssignmentStatus;
    private HospitalAssignmentStatus hospitalAssignmentStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
