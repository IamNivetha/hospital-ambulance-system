package com.lifeline.lifeline_service.trip.dto;

import com.lifeline.lifeline_service.trip.enums.ReassignedByRole;
import com.lifeline.lifeline_service.trip.enums.ReassignmentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripHospitalReassignmentResponse {
    private String reassignmentId;
    private String tripId;
    private int reassignmentNumber;
    private String previousHospitalId;
    private String newHospitalId;
    private String reason;
    private Integer originalEtaMinutes;
    private Integer newEtaMinutes;
    private Integer etaDeltaMinutes;
    private Boolean icuAvailableAtNew;
    private boolean patientConfirmed;
    private ReassignedByRole reassignedByRole;
    private String reassignedById;
    private ReassignmentType reassignmentType;
    private String externalHospitalName;
    private String externalHospitalAddress;
    private LocalDateTime reassignedAt;
}
