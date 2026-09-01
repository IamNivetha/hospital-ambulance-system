package com.lifeline.lifeline_service.hospital.dto;

import com.lifeline.lifeline_service.emergency.entity.EmergencyRequest;
import com.lifeline.lifeline_service.organization.entity.Organization;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class HospitalRankingRequest {
    private EmergencyRequest emergencyRequest;
    private List<Organization> candidateHospitals;
    private String ticketCode;
    private Map<String, Integer> availableBedsMap;
    private Map<String, Boolean> emergencyAvailableMap;
    private Map<String, Boolean> icuAvailableMap;
}
