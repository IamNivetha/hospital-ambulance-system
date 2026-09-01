package com.lifeline.lifeline_service.ambulance.service;

import com.lifeline.lifeline_service.ambulance.config.AmbulanceSearchConfig;
import com.lifeline.lifeline_service.ambulance.entity.Ambulance;
import com.lifeline.lifeline_service.ambulance.entity.AmbulanceCurrentLocation;
import com.lifeline.lifeline_service.ambulance.enums.AmbulanceStatus;
import com.lifeline.lifeline_service.ambulance.enums.AmbulanceType;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceCurrentLocationRepository;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceRepository;
import com.lifeline.lifeline_service.driver.entity.Driver;
import com.lifeline.lifeline_service.driver.entity.AmbulanceDriverHistory;
import com.lifeline.lifeline_service.driver.enums.AssignmentStatus;
import com.lifeline.lifeline_service.driver.enums.DriverStatus;
import com.lifeline.lifeline_service.driver.repository.AmbulanceDriverHistoryRepository;
import com.lifeline.lifeline_service.driver.repository.DriverRepository;
import com.lifeline.lifeline_service.emergency.entity.EmergencyCurrentLocation;
import com.lifeline.lifeline_service.emergency.entity.EmergencyRequest;
import com.lifeline.lifeline_service.emergency.enums.EmergencySeverity;
import com.lifeline.lifeline_service.emergency.repository.EmergencyCurrentLocationRepository;
import com.lifeline.lifeline_service.emergency.repository.EmergencyRequestRepository;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import com.lifeline.lifeline_service.trip.entity.Trip;
import com.lifeline.lifeline_service.trip.entity.TripDispatchLog;
import com.lifeline.lifeline_service.trip.enums.AmbulanceAssignmentStatus;
import com.lifeline.lifeline_service.trip.enums.TripStatus;
import com.lifeline.lifeline_service.trip.repository.TripDispatchLogRepository;
import com.lifeline.lifeline_service.trip.repository.TripRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AmbulanceDispatchServiceTest {

    private AmbulanceDispatchService dispatchService;

    @Mock
    private AmbulanceSearchConfig searchConfig;
    @Mock
    private AmbulanceRepository ambulanceRepository;
    @Mock
    private AmbulanceCurrentLocationRepository currentLocationRepository;
    @Mock
    private EmergencyRequestRepository emergencyRequestRepository;
    @Mock
    private TripRepository tripRepository;
    @Mock
    private TripDispatchLogRepository dispatchLogRepository;
    @Mock
    private OrganizationRepository organizationRepository;
    @Mock
    private DriverRepository driverRepository;
    @Mock
    private AmbulanceDriverHistoryRepository driverHistoryRepository;
    @Mock
    private EmergencyCurrentLocationRepository emergencyCurrentLocationRepository;
    @Mock
    private com.lifeline.lifeline_service.ambulance.client.AiRouteServiceClient aiRouteServiceClient;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        dispatchService = new AmbulanceDispatchService(
                searchConfig,
                ambulanceRepository,
                currentLocationRepository,
                emergencyRequestRepository,
                tripRepository,
                dispatchLogRepository,
                organizationRepository,
                driverRepository,
                driverHistoryRepository,
                emergencyCurrentLocationRepository,
                aiRouteServiceClient,
                eventPublisher
        );
    }

    @Test
    void testStartSearch_SuccessWithLiveLocationFallback() {
        String tripId = "trip-1";
        String requestId = "req-1";

        EmergencyRequest emergency = new EmergencyRequest();
        emergency.setRequestId(requestId);
        emergency.setSeverity(EmergencySeverity.Critical);
        emergency.setPickupLat(BigDecimal.valueOf(11.0000));
        emergency.setPickupLng(BigDecimal.valueOf(76.0000));

        when(emergencyRequestRepository.findById(requestId)).thenReturn(Optional.of(emergency));

        AmbulanceSearchConfig.TierConfig tier = new AmbulanceSearchConfig.TierConfig();
        tier.setRadiusStagesKm(List.of(10));
        tier.setPreferredTypes(List.of("CARDIAC"));
        tier.setSecondaryFallbackTypes(Collections.emptyList());
        tier.setLowestFallbackTypes(Collections.emptyList());

        when(searchConfig.getCritical()).thenReturn(tier);
        when(searchConfig.getMaxLocationAgeSeconds()).thenReturn(120);
        when(searchConfig.getOfferTimeoutSeconds()).thenReturn(30);
        when(searchConfig.getMaxRoutingCandidates()).thenReturn(10);

        // Cardiac is mapped to DB "Cardiac"
        List<String> dbAllowedTypes = List.of("Cardiac");

        Ambulance ambulance = new Ambulance();
        ambulance.setAmbulanceId("amb-1");
        ambulance.setAmbulanceType(AmbulanceType.CARDIAC);
        ambulance.setOrganizationId("org-1");
        ambulance.setStatus(AmbulanceStatus.available);

        when(ambulanceRepository.findCandidates(any(LocalDateTime.class), eq(dbAllowedTypes)))
                .thenReturn(List.of(ambulance));

        Driver driver = new Driver();
        driver.setDriverId("driver-1");
        driver.setStatus(DriverStatus.ONLINE);

        AmbulanceDriverHistory history = new AmbulanceDriverHistory();
        history.setDriverId("driver-1");
        history.setAmbulanceId("amb-1");

        when(driverHistoryRepository.findByAmbulanceIdAndAssignmentStatus("amb-1", AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(history));
        when(driverRepository.findById("driver-1")).thenReturn(Optional.of(driver));

        AmbulanceCurrentLocation loc = new AmbulanceCurrentLocation();
        loc.setAmbulanceId("amb-1");
        loc.setLatitude(BigDecimal.valueOf(11.0100)); // ~1.1 km away
        loc.setLongitude(BigDecimal.valueOf(76.0100));
        loc.setUpdatedAt(LocalDateTime.now());

        when(currentLocationRepository.findById("amb-1")).thenReturn(Optional.of(loc));

        // Stub live location of the patient (slightly different from initial request coordinates)
        EmergencyCurrentLocation livePatientLoc = new EmergencyCurrentLocation();
        livePatientLoc.setRequestId(requestId);
        livePatientLoc.setLatitude(BigDecimal.valueOf(11.0020));
        livePatientLoc.setLongitude(BigDecimal.valueOf(76.0020));

        when(emergencyCurrentLocationRepository.findById(requestId)).thenReturn(Optional.of(livePatientLoc));

        Organization organization = new Organization();
        organization.setOrganizationId("org-1");
        organization.setAmbulanceProviderType("private");

        when(organizationRepository.findById("org-1")).thenReturn(Optional.of(organization));

        Trip trip = new Trip();
        trip.setTripId(tripId);
        trip.setStatus(TripStatus.requested);
        trip.setAmbulanceAssignmentStatus(AmbulanceAssignmentStatus.SEARCHING);

        when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        when(ambulanceRepository.findById("amb-1")).thenReturn(Optional.of(ambulance));

        // Execute dispatch search (asynchronous logic executed directly in test context)
        dispatchService.startSearch(tripId, requestId);

        // Verify it checked the live emergency location
        verify(emergencyCurrentLocationRepository, times(2)).findById(requestId);
        // Verify it offered the trip to driver-1
        verify(tripRepository, atLeastOnce()).save(any(Trip.class));
    }
}
