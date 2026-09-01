package com.lifeline.lifeline_service.trip.dto;

import com.lifeline.lifeline_service.hospital.enums.WardType;
import com.lifeline.lifeline_service.trip.enums.BedReservationStatus;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BedReservationResponse {
    private String reservationId;
    private String tripId;
    private String organizationId;
    private WardType wardType;
    private BedReservationStatus status;
    private LocalDateTime lockedAt;
    private LocalDateTime releasedAt;
    private String releaseReason;
}
