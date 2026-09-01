package com.lifeline.lifeline_service.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiHospitalRecommendationRequest {
    private String ticketCode;
    private String severity;
    private String emergencyType;
    private PatientLocation patientLocation;
    private List<HospitalCandidate> candidates;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PatientLocation {
        private Double latitude;
        private Double longitude;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HospitalCandidate {
        private String organizationId;
        private Double distanceKm;
        private Integer availableBeds;
        private boolean specializationMatch;
        private boolean departmentMatch;
        private boolean emergencyAvailable;
        private boolean icuAvailable;
        private boolean oxygenAvailable;
        private boolean stabilizationCapable;
    }
}
