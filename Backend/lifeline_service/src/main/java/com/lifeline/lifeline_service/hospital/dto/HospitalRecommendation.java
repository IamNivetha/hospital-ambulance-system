package com.lifeline.lifeline_service.hospital.dto;

import com.lifeline.lifeline_service.organization.entity.Organization;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HospitalRecommendation {
    private Organization hospital;
    private double score;
    private String reason;
}
