package com.lifeline.lifeline_service.ambulance.service;

import com.lifeline.lifeline_service.ambulance.dto.LocationResponse;
import com.lifeline.lifeline_service.ambulance.dto.LocationUpdateRequest;
import com.lifeline.lifeline_service.ambulance.entity.Ambulance;
import com.lifeline.lifeline_service.ambulance.entity.AmbulanceCurrentLocation;
import com.lifeline.lifeline_service.ambulance.entity.AmbulanceGpsHistory;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceCurrentLocationRepository;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceGpsHistoryRepository;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceRepository;
import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.driver.entity.Driver;
import com.lifeline.lifeline_service.driver.enums.AssignmentStatus;
import com.lifeline.lifeline_service.driver.enums.DriverStatus;
import com.lifeline.lifeline_service.driver.repository.AmbulanceDriverHistoryRepository;
import com.lifeline.lifeline_service.driver.repository.DriverRepository;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import com.lifeline.lifeline_service.trip.repository.TripRepository;
import com.lifeline.lifeline_service.trip.entity.Trip;
import com.lifeline.lifeline_service.trip.enums.TripStatus;
import com.lifeline.lifeline_service.ambulance.dto.TripLocationUpdate;

import java.time.LocalDateTime;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AmbulanceLocationService {

    private final AmbulanceRepository ambulanceRepository;
    private final AmbulanceCurrentLocationRepository currentLocationRepository;
    private final AmbulanceGpsHistoryRepository gpsHistoryRepository;
    private final AmbulanceDriverHistoryRepository driverHistoryRepository;
    private final DriverRepository driverRepository;
    private final OrganizationRepository organizationRepository;
    private final TripRepository tripRepository;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Update or insert the current live coordinates of an ambulance.
     *
     * Authorization: the calling user must EITHER be
     *   (a) the driver currently assigned to this ambulance, OR
     *   (b) an organization admin (has an org record) whose org owns the ambulance.
     *
     * In a single @Transactional:
     *   1. Upsert ambulance_current_location (save replaces by PK).
     *   2. Append a new row to ambulance_gps_history.
     */
    @Transactional
    public LocationResponse updateLocation(Long userId, LocationUpdateRequest req) {
        Driver driver = driverRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found for user: " + userId));

        if (driver.getStatus() == DriverStatus.OFFLINE) {
            throw new BadRequestException("Location updates are only allowed when driver status is ONLINE or BUSY.");
        }

        String ambulanceId = driverHistoryRepository
                .findByDriverIdAndAssignmentStatus(driver.getDriverId(), AssignmentStatus.ACTIVE)
                .map(a -> a.getAmbulanceId())
                .orElseThrow(() -> new BadRequestException("No active ambulance assigned to driver: " + driver.getDriverId()));

        // 1. Upsert current location
        AmbulanceCurrentLocation current = currentLocationRepository.findById(ambulanceId)
                .orElse(AmbulanceCurrentLocation.builder().ambulanceId(ambulanceId).build());
        current.setLatitude(req.getLatitude());
        current.setLongitude(req.getLongitude());
        current.setUpdatedAt(LocalDateTime.now());
        currentLocationRepository.save(current);

        // 2. Append GPS history entry
        AmbulanceGpsHistory historyEntry = AmbulanceGpsHistory.builder()
                .ambulanceId(ambulanceId)
                .latitude(req.getLatitude())
                .longitude(req.getLongitude())
                .speed(req.getSpeed())
                .direction(req.getDirection())
                .recordedAt(LocalDateTime.now())
                .build();
        gpsHistoryRepository.save(historyEntry);

        // 3. Resolve active trip and broadcast to WebSocket
        List<TripStatus> trackingStatuses = List.of(
                TripStatus.assigned,
                TripStatus.en_route_patient,
                TripStatus.arrived_patient,
                TripStatus.patient_onboard,
                TripStatus.en_route_hospital,
                TripStatus.arrived_hospital
        );
        List<Trip> activeTrips = tripRepository.findByAmbulanceIdAndStatusIn(ambulanceId, trackingStatuses);
        if (!activeTrips.isEmpty()) {
            Trip activeTrip = activeTrips.get(0);
            Double speedVal = req.getSpeed() != null ? req.getSpeed().doubleValue() : null;
            Double dirVal = req.getDirection() != null ? req.getDirection().doubleValue() : null;

            TripLocationUpdate socketUpdate = TripLocationUpdate.builder()
                    .tripId(activeTrip.getTripId())
                    .ambulanceId(ambulanceId)
                    .latitude(req.getLatitude())
                    .longitude(req.getLongitude())
                    .speed(speedVal)
                    .direction(dirVal)
                    .timestamp(Instant.now())
                    .build();

            messagingTemplate.convertAndSend(
                    "/topic/trip/" + activeTrip.getTripId() + "/location",
                    socketUpdate
            );
        }

        return LocationResponse.builder()
                .ambulanceId(ambulanceId)
                .latitude(req.getLatitude())
                .longitude(req.getLongitude())
                .speed(req.getSpeed())
                .direction(req.getDirection())
                .updatedAt(current.getUpdatedAt() != null ? current.getUpdatedAt() : LocalDateTime.now())
                .build();
    }

    /**
     * Get the most recent known coordinates of an ambulance.
     * Authorization: caller must belong to the same organization as the ambulance.
     */
    @Transactional(readOnly = true)
    public LocationResponse getCurrentLocation(Long userId, String ambulanceId) {
        Ambulance ambulance = ambulanceRepository.findById(ambulanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + ambulanceId));

        verifyAccess(userId, ambulance);

        AmbulanceCurrentLocation location = currentLocationRepository.findById(ambulanceId)
                .orElseThrow(() -> new BadRequestException("No location data available yet for ambulance: " + ambulanceId));

        return LocationResponse.builder()
                .ambulanceId(ambulanceId)
                .latitude(location.getLatitude())
                .longitude(location.getLongitude())
                .updatedAt(location.getUpdatedAt())
                .build();
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Passes if the calling user is either:
     *  - A driver who is currently (ACTIVE) assigned to this ambulance, OR
     *  - An organization admin whose org_id matches the ambulance's org_id.
     */
    private void verifyAccess(Long userId, Ambulance ambulance) {
        // Check: is this user a driver assigned to this ambulance?
        Optional<Driver> driverOpt = driverRepository.findByUserId(userId);
        if (driverOpt.isPresent()) {
            Driver driver = driverOpt.get();
            boolean assignedToThisAmbulance = driverHistoryRepository
                    .findByDriverIdAndAssignmentStatus(driver.getDriverId(), AssignmentStatus.ACTIVE)
                    .map(a -> a.getAmbulanceId().equals(ambulance.getAmbulanceId()))
                    .orElse(false);
            if (assignedToThisAmbulance) return; // ✅ authorized
        }

        // Check: is this user an org admin who owns this ambulance?
        Optional<Organization> orgOpt = organizationRepository.findByUserId(userId);
        if (orgOpt.isPresent()) {
            if (orgOpt.get().getOrganizationId().equals(ambulance.getOrganizationId())) {
                return; // ✅ authorized
            }
        }

        throw new AccessDeniedException(
                "You are not authorized to access location data for ambulance: " + ambulance.getAmbulanceId());
    }
}
