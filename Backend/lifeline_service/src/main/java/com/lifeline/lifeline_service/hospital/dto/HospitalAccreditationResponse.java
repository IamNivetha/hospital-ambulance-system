package com.lifeline.lifeline_service.hospital.dto;

import com.lifeline.lifeline_service.hospital.enums.AccreditationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalAccreditationResponse {

    private Long accreditationId;
    private String organizationId;
    private AccreditationType accreditationType;
    private String otherName;
    private String certificateNumber;
    private LocalDate validFrom;
    private LocalDate validUntil;
    private LocalDateTime createdAt;
}
