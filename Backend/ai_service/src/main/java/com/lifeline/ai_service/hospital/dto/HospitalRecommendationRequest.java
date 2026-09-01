package com.lifeline.ai_service.hospital.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalRecommendationRequest {

    @NotNull(message = "Ticket code is required")
    private String ticketCode;

    @NotNull(message = "Severity is required")
    private String severity;

    @NotNull(message = "Emergency type is required")
    private String emergencyType;

    @NotNull(message = "Patient location is required")
    @Valid
    private PatientLocation patientLocation;

    @NotEmpty(message = "Candidates list cannot be empty")
    @Valid
    private List<HospitalCandidate> candidates;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PatientLocation {
        @NotNull(message = "Latitude is required")
        private Double latitude;
        @NotNull(message = "Longitude is required")
        private Double longitude;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HospitalCandidate {
        @NotNull(message = "Organization ID is required")
        private String organizationId;

        @NotNull(message = "Distance is required")
        private Double distanceKm;

        @NotNull(message = "Available beds count is required")
        private Integer availableBeds;

        private boolean specializationMatch;
        private boolean departmentMatch;
        private boolean emergencyAvailable;
        private boolean icuAvailable;
        private boolean oxygenAvailable;
        private boolean stabilizationCapable;
    }
}
