package com.lifeline.lifeline_service.medical.dto;

import lombok.Data;

@Data
public class MedicalInfoRequest {
    private String bloodGroup;
    private String allergies;
    private String chronicConditions;
    private String medications;
    private String insurance;
    private String notes;
    private Boolean shareWithHospital;
}
