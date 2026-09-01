package com.lifeline.lifeline_service.trip.dto;

import com.lifeline.lifeline_service.trip.enums.HospitalNetworkStatus;
import com.lifeline.lifeline_service.trip.enums.TripStatus;
import com.lifeline.lifeline_service.trip.enums.AmbulanceAssignmentStatus;
import com.lifeline.lifeline_service.trip.enums.HospitalAssignmentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripResponse {
    private String tripId;
    private String ticketCode;
    private String requestId;
    private Long patientId;
    private String driverId;
    private String ambulanceId;
    private String hospitalOrganizationId;
    private HospitalNetworkStatus hospitalNetworkStatus;
    private String externalHospitalName;
    private String externalHospitalAddress;
    private String externalHospitalPhone;
    private Byte reassignmentCount;
    private TripStatus status;
    private AmbulanceAssignmentStatus ambulanceAssignmentStatus;
    private HospitalAssignmentStatus hospitalAssignmentStatus;
    private BigDecimal fareAmount;
    private LocalDateTime createdAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime completedAt;
    private LocalDateTime updatedAt;
}
