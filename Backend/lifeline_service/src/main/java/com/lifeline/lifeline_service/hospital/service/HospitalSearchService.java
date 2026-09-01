package com.lifeline.lifeline_service.hospital.service;

import com.lifeline.lifeline_service.emergency.entity.EmergencyRequest;
import com.lifeline.lifeline_service.emergency.repository.EmergencyRequestRepository;
import com.lifeline.lifeline_service.hospital.config.HospitalSearchConfig;
import com.lifeline.lifeline_service.hospital.dto.HospitalRankingRequest;
import com.lifeline.lifeline_service.hospital.dto.HospitalRecommendation;
import com.lifeline.lifeline_service.hospital.dto.HospitalRankingResult;
import com.lifeline.lifeline_service.hospital.dto.RankingSource;
import com.lifeline.lifeline_service.hospital.enums.WardType;
import com.lifeline.lifeline_service.hospital.repository.HospitalBedAvailabilityRepository;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import com.lifeline.lifeline_service.trip.dto.BedReservationRequest;
import com.lifeline.lifeline_service.trip.entity.Trip;
import com.lifeline.lifeline_service.trip.enums.HospitalAssignmentStatus;
import com.lifeline.lifeline_service.trip.enums.TripStatus;
import com.lifeline.lifeline_service.trip.repository.TripRepository;
import com.lifeline.lifeline_service.trip.service.BedReservationService;
import com.lifeline.lifeline_service.emergency.service.AiAssignmentLogService;
import com.lifeline.lifeline_service.emergency.dto.AiAssignmentLogRequest;
import com.lifeline.lifeline_service.emergency.enums.AiAssignmentType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class HospitalSearchService {

    private final HospitalSearchConfig searchConfig;
    private final OrganizationRepository organizationRepository;
    private final EmergencyRequestRepository emergencyRequestRepository;
    private final TripRepository tripRepository;
    private final BedReservationService bedReservationService;
    private final HospitalBedAvailabilityRepository bedAvailabilityRepository;
    private final HospitalRankingService rankingService;
    private final AiAssignmentLogService aiAssignmentLogService;

    @Async
    public void startSearch(String tripId, String requestId) {
        log.info("Starting hospital search for trip {}, request {}", tripId, requestId);

        Trip trip = tripRepository.findById(tripId).orElse(null);
        if (trip == null || trip.getStatus() == TripStatus.cancelled || trip.getHospitalAssignmentStatus() == HospitalAssignmentStatus.RESERVED) {
            log.info("Trip {} is not in searchable state or bed already reserved. Stopping search.", tripId);
            return;
        }

        EmergencyRequest emergency = emergencyRequestRepository.findById(requestId).orElse(null);
        if (emergency == null) {
            log.error("Emergency request {} not found. Aborting hospital search.", requestId);
            return;
        }

        // Determine appropriate ward type and stages based on severity
        WardType wardType = determineWardType(String.valueOf(emergency.getSeverity()));
        HospitalSearchConfig.TierConfig tierConfig;
        String severity = String.valueOf(emergency.getSeverity()).toLowerCase();
        if (severity.contains("critical")) {
            tierConfig = searchConfig.getCritical();
        } else if (severity.contains("medium")) {
            tierConfig = searchConfig.getMedium();
        } else {
            tierConfig = searchConfig.getLow();
        }

        if (tierConfig == null) {
            log.error("No hospital search configuration found for severity: {}", emergency.getSeverity());
            return;
        }

        List<Integer> radiusStages = tierConfig.getRadiusStagesKm();

        // Get all active approved hospitals
        List<Organization> allHospitals = organizationRepository.findByOrgType(OrgType.hospital).stream()
                .filter(org -> org.getLatitude() != null && org.getLongitude() != null)
                .collect(Collectors.toList());

        // Outer loop: radius stages
        for (int radius : radiusStages) {
            log.info("Searching hospitals within {} km for trip {}", radius, tripId);

            // Pass 1: STRICT_MATCH (has specialization matching emergency request's emergency type/symptoms)
            boolean strictFound = runPass(tripId, emergency, allHospitals, radius, wardType, true);
            if (strictFound) {
                log.info("Hospital successfully reserved in STRICT_MATCH pass within {} km for trip {}", radius, tripId);
                return;
            }

            // Pass 2: STABILIZATION_CAPABLE (any hospital in the radius with available beds)
            boolean stabilizationFound = runPass(tripId, emergency, allHospitals, radius, wardType, false);
            if (stabilizationFound) {
                log.info("Hospital successfully reserved in STABILIZATION_CAPABLE pass within {} km for trip {}", radius, tripId);
                return;
            }
        }

        // If no hospital is reserved
        trip = tripRepository.findById(tripId).orElse(null);
        if (trip != null && trip.getHospitalAssignmentStatus() != HospitalAssignmentStatus.RESERVED) {
            trip.setHospitalAssignmentStatus(HospitalAssignmentStatus.NOT_FOUND);
            tripRepository.save(trip);
            log.warn("No suitable hospital found for trip {}", tripId);
        }
    }

    private boolean runPass(String tripId, EmergencyRequest emergency, List<Organization> allHospitals,
                            int radius, WardType wardType, boolean strictMatch) {
        String emergencyTypeLower = emergency.getEmergencyType() != null ? emergency.getEmergencyType().toLowerCase() : "";
        String symptomsLower = emergency.getSymptoms() != null ? emergency.getSymptoms().toLowerCase() : "";

        List<Organization> candidates = new ArrayList<>();
        Map<String, Integer> availableBedsMap = new HashMap<>();
        Map<String, Boolean> emergencyAvailableMap = new HashMap<>();
        Map<String, Boolean> icuAvailableMap = new HashMap<>();

        for (Organization hospital : allHospitals) {
            double distance = calculateDistance(
                    emergency.getPickupLat(), emergency.getPickupLng(),
                    hospital.getLatitude(), hospital.getLongitude()
            );

            if (distance <= radius) {
                // If strict match, verify specialization matches
                if (strictMatch) {
                    String spec = hospital.getHospitalSpecialization() != null ? hospital.getHospitalSpecialization().toLowerCase() : "";
                    boolean matchesSpec = !spec.isEmpty() && (emergencyTypeLower.contains(spec) || spec.contains(emergencyTypeLower) ||
                            symptomsLower.contains(spec) || spec.contains(symptomsLower));
                    if (!matchesSpec) {
                        continue;
                    }
                }

                // Verify bed availability record exists
                var avOpt = bedAvailabilityRepository.findByOrganizationIdAndWardType(hospital.getOrganizationId(), wardType);
                if (avOpt.isPresent() && avOpt.get().getAvailableCount() != null && avOpt.get().getAvailableCount() > 0) {
                    candidates.add(hospital);
                    availableBedsMap.put(hospital.getOrganizationId(), avOpt.get().getAvailableCount());

                    var emAv = bedAvailabilityRepository.findByOrganizationIdAndWardType(hospital.getOrganizationId(), WardType.emergency);
                    boolean emAvailable = emAv.isPresent() && emAv.get().getAvailableCount() != null && emAv.get().getAvailableCount() > 0;
                    emergencyAvailableMap.put(hospital.getOrganizationId(), emAvailable);

                    var icuAv = bedAvailabilityRepository.findByOrganizationIdAndWardType(hospital.getOrganizationId(), WardType.icu);
                    boolean icuAvailable = icuAv.isPresent() && icuAv.get().getAvailableCount() != null && icuAv.get().getAvailableCount() > 0;
                    icuAvailableMap.put(hospital.getOrganizationId(), icuAvailable);
                }
            }
        }

        if (candidates.isEmpty()) {
            return false;
        }

        String ticketCode = "TKT-UNKNOWN";
        Optional<Trip> tripOpt = tripRepository.findById(tripId);
        if (tripOpt.isPresent()) {
            ticketCode = tripOpt.get().getTicketCode();
        }

        // Rank candidates using RankingService
        HospitalRankingRequest rankingReq = HospitalRankingRequest.builder()
                .emergencyRequest(emergency)
                .candidateHospitals(candidates)
                .ticketCode(ticketCode)
                .availableBedsMap(availableBedsMap)
                .emergencyAvailableMap(emergencyAvailableMap)
                .icuAvailableMap(icuAvailableMap)
                .build();
        HospitalRankingResult rankingResult = rankingService.rank(rankingReq);
        List<HospitalRecommendation> rankedList = rankingResult != null ? rankingResult.getRecommendations() : new ArrayList<>();

        // Try atomic bed reservation updates sequentially
        for (HospitalRecommendation rec : rankedList) {
            Organization hospital = rec.getHospital();

            // Double check latest state of the trip before reserving
            Trip trip = tripRepository.findById(tripId).orElse(null);
            if (trip == null || trip.getStatus() == TripStatus.cancelled || trip.getHospitalAssignmentStatus() == HospitalAssignmentStatus.RESERVED) {
                return true; // Already reserved or cancelled, stop loop
            }

            try {
                // Attempt atomic bed reservation lock
                BedReservationRequest reservationReq = BedReservationRequest.builder()
                        .tripId(tripId)
                        .organizationId(hospital.getOrganizationId())
                        .wardType(wardType)
                        .build();

                bedReservationService.lockBed(reservationReq);

                // Commit successful reservation to Trip
                trip.setHospitalOrganizationId(hospital.getOrganizationId());
                trip.setHospitalAssignmentStatus(HospitalAssignmentStatus.RESERVED);
                tripRepository.save(trip);

                log.info("Reserved bed in ward {} at hospital {} for trip {}", wardType, hospital.getOrganizationId(), tripId);
                
                // Log AI assignment log
                logAiAssignment(emergency.getRequestId(), rankingResult, rec);
                
                return true;
            } catch (Exception ex) {
                log.warn("Atomic lock failed for hospital {} ward {} for trip {}: {}",
                        hospital.getOrganizationId(), wardType, tripId, ex.getMessage());
            }
        }

        return false;
    }

    private WardType determineWardType(String severity) {
        String sevLower = severity.toLowerCase();
        if (sevLower.contains("critical")) {
            return WardType.icu;
        }
        return WardType.general_ward;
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

    private void logAiAssignment(String requestId, HospitalRankingResult rankingResult, HospitalRecommendation selectedRec) {
        if (rankingResult == null || rankingResult.getRecommendations() == null || rankingResult.getRecommendations().isEmpty()) {
            return;
        }

        List<HospitalRecommendation> rankedList = rankingResult.getRecommendations();
        HospitalRecommendation firstRec = rankedList.get(0);
        String recommendedEntityId = firstRec.getHospital().getOrganizationId();
        String selectedEntityId = selectedRec.getHospital().getOrganizationId();

        String reasonStr;
        if (recommendedEntityId.equals(selectedEntityId)) {
            reasonStr = selectedRec.getReason();
        } else {
            reasonStr = "AI rank #1 could not reserve a bed; backend selected AI rank " + (rankedList.indexOf(selectedRec) + 1) + ". Reason: " + selectedRec.getReason();
        }

        if (rankingResult.getRankingSource() == RankingSource.MOCK_FALLBACK) {
            reasonStr = "[MOCK FALLBACK] " + reasonStr;
            if (rankingResult.getFailureReason() != null) {
                reasonStr += " (AI Failure: " + rankingResult.getFailureReason() + ")";
            }
        }

        try {
            AiAssignmentLogRequest logReq = AiAssignmentLogRequest.builder()
                    .requestId(requestId)
                    .assignmentType(AiAssignmentType.HOSPITAL)
                    .recommendedEntityId(recommendedEntityId)
                    .selectedEntityId(selectedEntityId)
                    .recommendationScore(BigDecimal.valueOf(selectedRec.getScore()))
                    .reason(reasonStr)
                    .modelName(rankingResult.getModelName() != null ? rankingResult.getModelName() : "MOCK_FALLBACK")
                    .modelVersion(rankingResult.getModelVersion() != null ? rankingResult.getModelVersion() : "1.0")
                    .inputSnapshot(rankingResult.getInputSnapshot())
                    .outputSnapshot(rankingResult.getOutputSnapshot())
                    .overriddenByAdmin(false)
                    .build();

            aiAssignmentLogService.createAiLog(logReq);
            log.info("Saved AI hospital ranking assignment log for request {}", requestId);
        } catch (Exception e) {
            log.error("Failed to log AI assignment log: {}", e.getMessage(), e);
        }
    }
}
