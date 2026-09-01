package com.lifeline.lifeline_service.medical.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalInfoResponse {
    private Long medicalInfoId;
    private Long patientId;
    private String bloodGroup;
    private String allergies;
    private String chronicConditions;
    private String medications;
    private String insurance;
    private String notes;
    private Boolean shareWithHospital;
    private LocalDateTime updatedAt;
}
