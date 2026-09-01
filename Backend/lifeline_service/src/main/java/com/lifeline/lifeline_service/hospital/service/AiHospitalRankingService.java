package com.lifeline.lifeline_service.hospital.service;

import tools.jackson.databind.ObjectMapper;
import com.lifeline.lifeline_service.emergency.entity.EmergencyRequest;
import com.lifeline.lifeline_service.hospital.client.AiHospitalServiceClient;
import com.lifeline.lifeline_service.hospital.dto.AiHospitalRecommendationRequest;
import com.lifeline.lifeline_service.hospital.dto.AiHospitalRecommendationResponse;
import com.lifeline.lifeline_service.hospital.dto.HospitalRankingRequest;
import com.lifeline.lifeline_service.hospital.dto.HospitalRankingResult;
import com.lifeline.lifeline_service.hospital.dto.HospitalRecommendation;
import com.lifeline.lifeline_service.hospital.dto.RankingSource;
import com.lifeline.lifeline_service.organization.entity.Organization;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service("aiHospitalRankingService")
@Primary
@Slf4j
public class AiHospitalRankingService implements HospitalRankingService {

    private final AiHospitalServiceClient aiClient;
    private final ObjectMapper objectMapper;
    private final HospitalRankingService mockHospitalRankingService;

    public AiHospitalRankingService(
            AiHospitalServiceClient aiClient,
            ObjectMapper objectMapper,
            @Qualifier("mockHospitalRankingService")
            HospitalRankingService mockHospitalRankingService
    ) {
        this.aiClient = aiClient;
        this.objectMapper = objectMapper;
        this.mockHospitalRankingService = mockHospitalRankingService;
    }

    @Override
    public HospitalRankingResult rank(HospitalRankingRequest request) {
        log.info("Attempting real AI hospital ranking for candidates size: {}", 
                request.getCandidateHospitals() != null ? request.getCandidateHospitals().size() : 0);

        try {
            return rankUsingAi(request);
        } catch (Exception ex) {
            log.warn("AI hospital ranking failed. Falling back to deterministic ranking.", ex);
            HospitalRankingResult mockResult = mockHospitalRankingService.rank(request);
            if (mockResult != null) {
                mockResult.setFailureReason(ex.toString());
            }
            return mockResult;
        }
    }

    private HospitalRankingResult rankUsingAi(HospitalRankingRequest request) throws Exception {
        if (request.getCandidateHospitals() == null || request.getCandidateHospitals().isEmpty()) {
            return HospitalRankingResult.builder()
                    .recommendations(new ArrayList<>())
                    .rankingSource(RankingSource.OPENAI)
                    .build();
        }

        EmergencyRequest emergency = request.getEmergencyRequest();
        String ticketCode = request.getTicketCode() != null ? request.getTicketCode() : "TKT-UNKNOWN";

        // Map candidates to AI DTOs
        List<AiHospitalRecommendationRequest.HospitalCandidate> candidates = new ArrayList<>();
        for (Organization hospital : request.getCandidateHospitals()) {
            double distance = calculateDistance(
                    emergency.getPickupLat(), emergency.getPickupLng(),
                    hospital.getLatitude(), hospital.getLongitude()
            );

            int availableBeds = 0;
            if (request.getAvailableBedsMap() != null) {
                availableBeds = request.getAvailableBedsMap().getOrDefault(hospital.getOrganizationId(), 0);
            }

            boolean emergencyAvailable = false;
            if (request.getEmergencyAvailableMap() != null) {
                emergencyAvailable = request.getEmergencyAvailableMap().getOrDefault(hospital.getOrganizationId(), false);
            }

            boolean icuAvailable = false;
            if (request.getIcuAvailableMap() != null) {
                icuAvailable = request.getIcuAvailableMap().getOrDefault(hospital.getOrganizationId(), false);
            }

            // Specialization Match
            String emergencyTypeLower = emergency.getEmergencyType() != null ? emergency.getEmergencyType().toLowerCase() : "";
            String symptomsLower = emergency.getSymptoms() != null ? emergency.getSymptoms().toLowerCase() : "";
            String spec = hospital.getHospitalSpecialization() != null ? hospital.getHospitalSpecialization().toLowerCase() : "";
            boolean matchesSpec = !spec.isEmpty() && (emergencyTypeLower.contains(spec) || spec.contains(emergencyTypeLower) ||
                    symptomsLower.contains(spec) || spec.contains(symptomsLower));

            candidates.add(AiHospitalRecommendationRequest.HospitalCandidate.builder()
                    .organizationId(hospital.getOrganizationId())
                    .distanceKm(distance)
                    .availableBeds(availableBeds)
                    .specializationMatch(matchesSpec)
                    .departmentMatch(matchesSpec)
                    .emergencyAvailable(emergencyAvailable)
                    .icuAvailable(icuAvailable)
                    .oxygenAvailable(availableBeds > 0)
                    .stabilizationCapable(true)
                    .build());
        }

        AiHospitalRecommendationRequest.PatientLocation patientLocation = AiHospitalRecommendationRequest.PatientLocation.builder()
                .latitude(emergency.getPickupLat() != null ? emergency.getPickupLat().doubleValue() : 0.0)
                .longitude(emergency.getPickupLng() != null ? emergency.getPickupLng().doubleValue() : 0.0)
                .build();

        AiHospitalRecommendationRequest aiRequest = AiHospitalRecommendationRequest.builder()
                .ticketCode(ticketCode)
                .severity(String.valueOf(emergency.getSeverity()))
                .emergencyType(emergency.getEmergencyType())
                .patientLocation(patientLocation)
                .candidates(candidates)
                .build();

        AiHospitalRecommendationResponse aiResponse = aiClient.getRecommendations(aiRequest);
        if (aiResponse == null || aiResponse.getRecommendations() == null || aiResponse.getRecommendations().isEmpty()) {
            throw new RuntimeException("AI service returned empty or null recommendations.");
        }

        String inputSnapshot = objectMapper.writeValueAsString(aiRequest);
        String outputSnapshot = objectMapper.writeValueAsString(aiResponse);

        Map<String, Organization> orgMap = request.getCandidateHospitals().stream()
                .collect(Collectors.toMap(Organization::getOrganizationId, org -> org));

        List<HospitalRecommendation> recommendations = new ArrayList<>();
        for (AiHospitalRecommendationResponse.RecommendationDto rec : aiResponse.getRecommendations()) {
            Organization hospital = orgMap.get(rec.getOrganizationId());
            if (hospital == null) {
                log.warn("AI returned unknown organizationId: {}", rec.getOrganizationId());
                continue;
            }

            recommendations.add(HospitalRecommendation.builder()
                    .hospital(hospital)
                    .score(rec.getScore())
                    .reason(rec.getReason())
                    .build());
        }

        if (recommendations.isEmpty()) {
            throw new RuntimeException("No valid recommendations mapped back to candidates.");
        }

        List<HospitalRecommendation> sortedRecommendations = recommendations.stream()
                .sorted(Comparator.comparingDouble(HospitalRecommendation::getScore).reversed())
                .collect(Collectors.toList());

        return HospitalRankingResult.builder()
                .recommendations(sortedRecommendations)
                .modelName(aiResponse.getModel())
                .modelVersion("1.0")
                .inputSnapshot(inputSnapshot)
                .outputSnapshot(outputSnapshot)
                .rankingSource(RankingSource.OPENAI)
                .build();
    }

    private double calculateDistance(BigDecimal lat1, BigDecimal lng1, BigDecimal lat2, BigDecimal lng2) {
        if (lat1 == null || lng1 == null || lat2 == null || lng2 == null) return Double.MAX_VALUE;
        double dLat = Math.toRadians(lat2.doubleValue() - lat1.doubleValue());
        double dLng = Math.toRadians(lng2.doubleValue() - lng1.doubleValue());
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1.doubleValue())) * Math.cos(Math.toRadians(lat2.doubleValue())) *
                   Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return 6371 * c;
    }
}
