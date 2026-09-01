package com.lifeline.lifeline_service.ambulance.service;

import com.lifeline.lifeline_service.ambulance.config.AmbulanceSearchConfig;
import com.lifeline.lifeline_service.ambulance.entity.Ambulance;
import com.lifeline.lifeline_service.ambulance.entity.AmbulanceCurrentLocation;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceCurrentLocationRepository;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceRepository;
import com.lifeline.lifeline_service.driver.entity.Driver;
import com.lifeline.lifeline_service.driver.repository.DriverRepository;
import com.lifeline.lifeline_service.emergency.entity.EmergencyRequest;
import com.lifeline.lifeline_service.emergency.repository.EmergencyRequestRepository;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import com.lifeline.lifeline_service.driver.enums.AssignmentStatus;
import com.lifeline.lifeline_service.driver.enums.DriverStatus;
import com.lifeline.lifeline_service.driver.repository.AmbulanceDriverHistoryRepository;
import com.lifeline.lifeline_service.trip.entity.Trip;
import com.lifeline.lifeline_service.trip.entity.TripDispatchLog;
import com.lifeline.lifeline_service.trip.enums.AmbulanceAssignmentStatus;
import com.lifeline.lifeline_service.trip.enums.DispatchEventType;
import com.lifeline.lifeline_service.trip.enums.TripStatus;
import com.lifeline.lifeline_service.trip.repository.TripDispatchLogRepository;
import com.lifeline.lifeline_service.trip.repository.TripRepository;
import com.lifeline.lifeline_service.trip.event.AmbulanceOfferCreatedEvent;
import com.lifeline.lifeline_service.ambulance.dto.AmbulanceCandidate;
import com.lifeline.lifeline_service.ambulance.client.AiRouteServiceClient;
import com.lifeline.lifeline_service.ambulance.dto.AiRouteOptimizationResponse;
import com.lifeline.lifeline_service.emergency.repository.EmergencyCurrentLocationRepository;
import com.lifeline.lifeline_service.emergency.entity.EmergencyCurrentLocation;
import org.springframework.context.ApplicationEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AmbulanceDispatchService {

    private final AmbulanceSearchConfig searchConfig;
    private final AmbulanceRepository ambulanceRepository;
    private final AmbulanceCurrentLocationRepository currentLocationRepository;
    private final EmergencyRequestRepository emergencyRequestRepository;
    private final TripRepository tripRepository;
    private final TripDispatchLogRepository dispatchLogRepository;
    private final OrganizationRepository organizationRepository;
    private final DriverRepository driverRepository;
    private final AmbulanceDriverHistoryRepository driverHistoryRepository;
    private final EmergencyCurrentLocationRepository emergencyCurrentLocationRepository;
    private final AiRouteServiceClient aiRouteServiceClient;
    private final ApplicationEventPublisher eventPublisher;

    @Async
    public void startSearch(String tripId, String requestId) {
        log.info("Starting nested-loop ambulance dispatch search for trip {}, request {}", tripId, requestId);

        // Load emergency request & trip
        EmergencyRequest emergency = emergencyRequestRepository.findById(requestId).orElse(null);
        if (emergency == null) {
            log.error("Emergency request {} not found. Aborting dispatch search.", requestId);
            return;
        }

        // Get search radius stages and capability tiers based on severity
        AmbulanceSearchConfig.TierConfig tierConfig;
        String severity = String.valueOf(emergency.getSeverity()).toLowerCase();
        if (severity.contains("critical")) {
            tierConfig = searchConfig.getCritical();
        } else if (severity.contains("medium")) {
            tierConfig = searchConfig.getMedium();
        } else {
            tierConfig = searchConfig.getLow();
        }

        if (tierConfig == null) {
            log.error("No search configuration found for severity: {}", emergency.getSeverity());
            return;
        }

        List<Integer> radiusStages = tierConfig.getRadiusStagesKm();
        List<List<String>> capabilityTiers = Arrays.asList(
                tierConfig.getPreferredTypes(),
                tierConfig.getSecondaryFallbackTypes(),
                tierConfig.getLowestFallbackTypes()
        );

        int attemptCount = 1;

        // Outer loop: Search radius stages
        for (int radius : radiusStages) {
            log.info("Searching within radius: {} km for trip: {}", radius, tripId);

            // Inner loop: Capability tiers
            for (List<String> allowedTypes : capabilityTiers) {
                if (allowedTypes == null || allowedTypes.isEmpty()) {
                    continue;
                }

                log.info("Checking capability tier: {} for trip: {}", allowedTypes, tripId);

                // Convert uppercase configuration allowed types into database-compatible representations
                List<String> dbAllowedTypes = allowedTypes.stream()
                        .map(typeStr -> {
                            try {
                                com.lifeline.lifeline_service.ambulance.enums.AmbulanceType type =
                                        com.lifeline.lifeline_service.ambulance.enums.AmbulanceType.valueOf(typeStr.toUpperCase());
                                return new com.lifeline.lifeline_service.ambulance.enums.AmbulanceTypeConverter().convertToDatabaseColumn(type);
                            } catch (Exception e) {
                                return typeStr;
                            }
                        })
                        .collect(Collectors.toList());

                // Fetch candidate ambulances
                LocalDateTime freshnessCutoff = LocalDateTime.now().minusSeconds(searchConfig.getMaxLocationAgeSeconds());
                List<Ambulance> candidates = ambulanceRepository.findCandidates(freshnessCutoff, dbAllowedTypes);

                // Process candidates: calculate distance and filter out of radius or offered elsewhere
                List<AmbulanceCandidate> eligibleCandidates = new ArrayList<>();
                for (Ambulance candidate : candidates) {
                    // Check if driver has a active pending offer (timeout period has not elapsed)
                    if (hasConflictingActiveOffer(candidate.getAmbulanceId())) {
                        continue;
                    }

                    // Get current coordinates
                    AmbulanceCurrentLocation loc = currentLocationRepository.findById(candidate.getAmbulanceId()).orElse(null);
                    if (loc == null || loc.getLatitude() == null || loc.getLongitude() == null) {
                        continue;
                    }

                    // Look up active driver for this ambulance to associate with candidate
                    Optional<Driver> activeDriverOpt = getAssignedDriver(candidate.getAmbulanceId());
                    if (!activeDriverOpt.isPresent()) {
                        continue;
                    }
                    Driver activeDriver = activeDriverOpt.get();

                    // Check for live emergency location, fall back to initial pickup location if not updated
                    BigDecimal patientLat = emergency.getPickupLat();
                    BigDecimal patientLng = emergency.getPickupLng();
                    EmergencyCurrentLocation currentPatientLoc = emergencyCurrentLocationRepository.findById(requestId).orElse(null);
                    if (currentPatientLoc != null && currentPatientLoc.getLatitude() != null && currentPatientLoc.getLongitude() != null) {
                        patientLat = currentPatientLoc.getLatitude();
                        patientLng = currentPatientLoc.getLongitude();
                    }

                    double distance = calculateDistance(
                            patientLat, patientLng,
                            loc.getLatitude(), loc.getLongitude()
                    );

                    if (distance <= radius) {
                        // Find organization to check provider type preference
                        Organization org = organizationRepository.findById(candidate.getOrganizationId()).orElse(null);
                        String providerType = org != null ? org.getAmbulanceProviderType() : "";
                        
                        eligibleCandidates.add(AmbulanceCandidate.builder()
                                .ambulanceId(candidate.getAmbulanceId())
                                .driverId(activeDriver.getDriverId())
                                .ambulanceType(candidate.getAmbulanceType())
                                .organizationId(candidate.getOrganizationId())
                                .providerType(providerType)
                                .driverLatitude(loc.getLatitude())
                                .driverLongitude(loc.getLongitude())
                                .locationUpdatedAt(loc.getUpdatedAt())
                                .haversineDistanceKm(distance)
                                .routeAvailable(false)
                                .build());
                    }
                }

                // Sort initially by preliminary order (Haversine distance)
                eligibleCandidates.sort((c1, c2) -> Double.compare(c1.getHaversineDistanceKm(), c2.getHaversineDistanceKm()));

                // Apply route optimization only to the top N candidates
                int limit = Math.min(eligibleCandidates.size(), searchConfig.getMaxRoutingCandidates());
                for (int i = 0; i < limit; i++) {
                    AmbulanceCandidate cand = eligibleCandidates.get(i);
                    BigDecimal patientLat = emergency.getPickupLat();
                    BigDecimal patientLng = emergency.getPickupLng();
                    EmergencyCurrentLocation currentPatientLoc = emergencyCurrentLocationRepository.findById(requestId).orElse(null);
                    if (currentPatientLoc != null && currentPatientLoc.getLatitude() != null && currentPatientLoc.getLongitude() != null) {
                        patientLat = currentPatientLoc.getLatitude();
                        patientLng = currentPatientLoc.getLongitude();
                    }

                    try {
                        AiRouteOptimizationResponse routeRes = aiRouteServiceClient.calculateRoute(
                                cand.getDriverLatitude(), cand.getDriverLongitude(),
                                patientLat, patientLng
                        );
                        if (routeRes != null && routeRes.isRouteAvailable()) {
                            cand.setRoadDistanceKm(routeRes.getRoadDistanceKm());
                            cand.setEstimatedDurationMinutes(routeRes.getEstimatedDurationMinutes());
                            cand.setRouteAvailable(true);
                        }
                    } catch (Exception e) {
                        log.warn("Failed to calculate road route from driver {} to patient: {}. Falling back to Haversine.",
                                cand.getDriverId(), e.getMessage());
                    }
                }

                // Final Re-sort (Option A):
                // 1. Sort by ETA (estimatedDurationMinutes) when BOTH candidates have route data
                // 2. Prioritize routed candidates over unrouted candidates (place unrouted at the back)
                // 3. Fall back to haversineDistanceKm comparison if either is missing route data
                eligibleCandidates.sort((c1, c2) -> {
                    if (c1.isRouteAvailable() && c2.isRouteAvailable()) {
                        return Integer.compare(c1.getEstimatedDurationMinutes(), c2.getEstimatedDurationMinutes());
                    } else if (c1.isRouteAvailable()) {
                        return -1; // c1 (routed) comes before c2 (unrouted)
                    } else if (c2.isRouteAvailable()) {
                        return 1;  // c2 (routed) comes before c1 (unrouted)
                    }
                    return Double.compare(c1.getHaversineDistanceKm(), c2.getHaversineDistanceKm());
                });

                Set<String> offeredAmbulanceIds = new HashSet<>();

                // Sequentially offer to sorted candidates
                for (AmbulanceCandidate cand : eligibleCandidates) {
                    // Prevent duplicate offers to the same ambulance in the same stage
                    if (offeredAmbulanceIds.contains(cand.getAmbulanceId())) {
                        continue;
                    }
                    offeredAmbulanceIds.add(cand.getAmbulanceId());

                    // Reload Trip to check if it's already assigned or cancelled by patient
                    Trip trip = tripRepository.findById(tripId).orElse(null);
                    if (trip == null || trip.getStatus() != TripStatus.requested || trip.getAmbulanceAssignmentStatus() == AmbulanceAssignmentStatus.ASSIGNED) {
                        log.info("Trip {} is no longer in searchable state (status={}, assignment={}). Stopping search.",
                                tripId, trip != null ? trip.getStatus() : "null", trip != null ? trip.getAmbulanceAssignmentStatus() : "null");
                        return;
                    }

                    // Reload Ambulance and confirm it is still available
                    Ambulance currentAmb = ambulanceRepository.findById(cand.getAmbulanceId()).orElse(null);
                    if (currentAmb == null || currentAmb.getStatus() != com.lifeline.lifeline_service.ambulance.enums.AmbulanceStatus.available) {
                        log.info("Ambulance {} is no longer available (status={}). Skipping candidate.",
                                cand.getAmbulanceId(), currentAmb != null ? currentAmb.getStatus() : "null");
                        continue;
                    }

                    // Reload Driver and check if they are still online and assigned to this ambulance
                    Optional<Driver> driverOpt = driverRepository.findById(cand.getDriverId())
                            .filter(d -> d.getStatus() == DriverStatus.ONLINE);
                    if (!driverOpt.isPresent()) {
                        log.info("Driver {} is no longer online. Skipping candidate.", cand.getDriverId());
                        continue;
                    }
                    Driver driver = driverOpt.get();

                    boolean stillAssigned = driverHistoryRepository.findByAmbulanceIdAndAssignmentStatus(cand.getAmbulanceId(), AssignmentStatus.ACTIVE)
                            .map(history -> history.getDriverId().equals(driver.getDriverId()))
                            .orElse(false);
                    if (!stillAssigned) {
                        log.info("Driver {} is no longer assigned to ambulance {}. Skipping candidate.",
                                driver.getDriverId(), cand.getAmbulanceId());
                        continue;
                    }

                    // Send sequential offer
                    if (cand.isRouteAvailable()) {
                        log.info("Offering trip {} to driver {} on ambulance {} (Haversine {} km, Road {} km, ETA {} min)",
                                tripId, driver.getDriverId(), cand.getAmbulanceId(), cand.getHaversineDistanceKm(),
                                cand.getRoadDistanceKm(), cand.getEstimatedDurationMinutes());
                    } else {
                        log.info("Offering trip {} to driver {} on ambulance {} (Haversine {} km, Route unavailable)",
                                tripId, driver.getDriverId(), cand.getAmbulanceId(), cand.getHaversineDistanceKm());
                    }

                    // Set offered driver on Trip
                    trip.setDriverId(driver.getDriverId());
                    trip.setAmbulanceId(cand.getAmbulanceId());
                    trip.setAmbulanceAssignmentStatus(AmbulanceAssignmentStatus.OFFERED);
                    tripRepository.save(trip);

                    // Log dispatch offer
                    TripDispatchLog logEntry = TripDispatchLog.builder()
                            .tripId(tripId)
                            .driverId(driver.getDriverId())
                            .attemptNumber((byte) attemptCount++)
                            .eventType(DispatchEventType.offered)
                            .build();
                    dispatchLogRepository.save(logEntry);

                    eventPublisher.publishEvent(new AmbulanceOfferCreatedEvent(this, tripId, driver.getDriverId()));

                    // Wait for driver response (accept/reject/timeout)
                    boolean accepted = waitForDriverResponse(tripId, driver.getDriverId(), searchConfig.getOfferTimeoutSeconds());
                    if (accepted) {
                        log.info("Trip {} successfully accepted by driver {}", tripId, driver.getDriverId());
                        return;
                    }

                    // If timed out or rejected, clear offered details and continue searching
                    trip = tripRepository.findById(tripId).orElse(null);
                    if (trip != null && trip.getAmbulanceAssignmentStatus() == AmbulanceAssignmentStatus.OFFERED) {
                        trip.setDriverId(null);
                        trip.setAmbulanceId(null);
                        trip.setAmbulanceAssignmentStatus(AmbulanceAssignmentStatus.SEARCHING);
                        tripRepository.save(trip);
                    }
                }
            }
        }

        // If we reach here, no ambulance accepted the dispatch
        Trip trip = tripRepository.findById(tripId).orElse(null);
        if (trip != null && trip.getAmbulanceAssignmentStatus() != AmbulanceAssignmentStatus.ASSIGNED) {
            trip.setAmbulanceAssignmentStatus(AmbulanceAssignmentStatus.NOT_FOUND);
            tripRepository.save(trip);
            log.warn("No ambulance found for trip {}.", tripId);
        }
    }

    private boolean hasConflictingActiveOffer(String ambulanceId) {
        // Find active driver assigned to this ambulance
        Optional<Driver> driverOpt = getAssignedDriver(ambulanceId);
        if (!driverOpt.isPresent()) return true;

        Driver driver = driverOpt.get();
        // Cutoff is the offer timeout period ago
        LocalDateTime cutoff = LocalDateTime.now().minusSeconds(searchConfig.getOfferTimeoutSeconds());
        List<TripDispatchLog> logs = dispatchLogRepository.findByDriverIdAndCreatedAtAfter(driver.getDriverId(), cutoff);

        // Find if there is any 'offered' log with no subsequent accept/reject/timeout
        for (TripDispatchLog offeredLog : logs) {
            if (offeredLog.getEventType() == DispatchEventType.offered) {
                // Check if this offered log has a matching accept/reject/timeout log for same trip
                boolean completed = logs.stream().anyMatch(l -> l.getTripId().equals(offeredLog.getTripId()) &&
                        (l.getEventType() == DispatchEventType.accepted ||
                         l.getEventType() == DispatchEventType.rejected ||
                         l.getEventType() == DispatchEventType.timeout));
                if (!completed) {
                    return true; // Driver has a pending active offer
                }
            }
        }
        return false;
    }

    private Optional<Driver> getAssignedDriver(String ambulanceId) {
        return driverHistoryRepository.findByAmbulanceIdAndAssignmentStatus(ambulanceId, AssignmentStatus.ACTIVE)
                .flatMap(history -> driverRepository.findById(history.getDriverId()))
                .filter(d -> d.getStatus() == DriverStatus.ONLINE);
    }

    private boolean waitForDriverResponse(String tripId, String driverId, int timeoutSeconds) {
        long expiry = System.currentTimeMillis() + timeoutSeconds * 1000L;
        while (System.currentTimeMillis() < expiry) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }

            // Reload Trip to check current status
            Trip trip = tripRepository.findById(tripId).orElse(null);
            if (trip == null || trip.getStatus() == TripStatus.cancelled) {
                return false;
            }
            if (trip.getAmbulanceAssignmentStatus() == AmbulanceAssignmentStatus.ASSIGNED) {
                return true; // accepted
            }

            // Check if rejected explicitly
            List<TripDispatchLog> logs = dispatchLogRepository.findByTripIdOrderByCreatedAtDesc(tripId);
            boolean rejected = logs.stream().anyMatch(l -> l.getDriverId().equals(driverId) && l.getEventType() == DispatchEventType.rejected);
            if (rejected) {
                return false;
            }
        }

        // If timed out, log timeout
        log.info("Offer for trip {} timed out for driver {}", tripId, driverId);
        dispatchLogRepository.save(TripDispatchLog.builder()
                .tripId(tripId)
                .driverId(driverId)
                .attemptNumber((byte) (dispatchLogRepository.countByTripId(tripId) + 1))
                .eventType(DispatchEventType.timeout)
                .build());

        return false;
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
