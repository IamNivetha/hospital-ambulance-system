package com.lifeline.lifeline_service.ambulance.service;

import com.lifeline.lifeline_service.ambulance.dto.LocationUpdateRequest;
import com.lifeline.lifeline_service.ambulance.entity.AmbulanceCurrentLocation;
import com.lifeline.lifeline_service.ambulance.entity.AmbulanceGpsHistory;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceCurrentLocationRepository;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceGpsHistoryRepository;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceRepository;
import com.lifeline.lifeline_service.driver.entity.Driver;
import com.lifeline.lifeline_service.driver.entity.AmbulanceDriverHistory;
import com.lifeline.lifeline_service.driver.enums.AssignmentStatus;
import com.lifeline.lifeline_service.driver.enums.DriverStatus;
import com.lifeline.lifeline_service.driver.repository.AmbulanceDriverHistoryRepository;
import com.lifeline.lifeline_service.driver.repository.DriverRepository;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import com.lifeline.lifeline_service.trip.entity.Trip;
import com.lifeline.lifeline_service.trip.enums.TripStatus;
import com.lifeline.lifeline_service.trip.repository.TripRepository;
import com.lifeline.lifeline_service.ambulance.dto.TripLocationUpdate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AmbulanceLocationWebSocketTest {

    private AmbulanceLocationService locationService;

    @Mock
    private AmbulanceRepository ambulanceRepository;
    @Mock
    private AmbulanceCurrentLocationRepository currentLocationRepository;
    @Mock
    private AmbulanceGpsHistoryRepository gpsHistoryRepository;
    @Mock
    private AmbulanceDriverHistoryRepository driverHistoryRepository;
    @Mock
    private DriverRepository driverRepository;
    @Mock
    private OrganizationRepository organizationRepository;
    @Mock
    private TripRepository tripRepository;
    @Mock
    private SimpMessagingTemplate messagingTemplate;

    private Long driverUserId = 123L;
    private String driverId = "driver-123";
    private String ambulanceId = "amb-123";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        locationService = new AmbulanceLocationService(
                ambulanceRepository,
                currentLocationRepository,
                gpsHistoryRepository,
                driverHistoryRepository,
                driverRepository,
                organizationRepository,
                tripRepository,
                messagingTemplate
        );
    }

    @Test
    void testUpdateLocation_WithActiveTrip_BroadcastsWebSocket() {
        // Arrange
        Driver driver = new Driver();
        driver.setDriverId(driverId);
        driver.setStatus(DriverStatus.ONLINE);
        when(driverRepository.findByUserId(driverUserId)).thenReturn(Optional.of(driver));

        AmbulanceDriverHistory history = new AmbulanceDriverHistory();
        history.setAmbulanceId(ambulanceId);
        when(driverHistoryRepository.findByDriverIdAndAssignmentStatus(driverId, AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(history));

        when(currentLocationRepository.findById(ambulanceId)).thenReturn(Optional.empty());

        Trip trip = new Trip();
        trip.setTripId("trip-abc");
        trip.setStatus(TripStatus.en_route_patient);
        when(tripRepository.findByAmbulanceIdAndStatusIn(eq(ambulanceId), any())).thenReturn(List.of(trip));

        LocationUpdateRequest req = LocationUpdateRequest.builder()
                .latitude(BigDecimal.valueOf(11.0168))
                .longitude(BigDecimal.valueOf(76.9558))
                .speed(BigDecimal.valueOf(42.5))
                .direction(BigDecimal.valueOf(120.0))
                .build();

        // Act
        locationService.updateLocation(driverUserId, req);

        // Assert
        verify(currentLocationRepository).save(any(AmbulanceCurrentLocation.class));
        verify(gpsHistoryRepository).save(any(AmbulanceGpsHistory.class));

        ArgumentCaptor<TripLocationUpdate> captor = ArgumentCaptor.forClass(TripLocationUpdate.class);
        verify(messagingTemplate).convertAndSend(eq("/topic/trip/trip-abc/location"), captor.capture());

        TripLocationUpdate pushed = captor.getValue();
        assertEquals("trip-abc", pushed.getTripId());
        assertEquals(ambulanceId, pushed.getAmbulanceId());
        assertEquals(BigDecimal.valueOf(11.0168), pushed.getLatitude());
        assertEquals(BigDecimal.valueOf(76.9558), pushed.getLongitude());
        assertEquals(42.5, pushed.getSpeed());
        assertEquals(120.0, pushed.getDirection());
        assertNotNull(pushed.getTimestamp());
    }

    @Test
    void testUpdateLocation_NoActiveTrip_NoBroadcast() {
        // Arrange
        Driver driver = new Driver();
        driver.setDriverId(driverId);
        driver.setStatus(DriverStatus.ONLINE);
        when(driverRepository.findByUserId(driverUserId)).thenReturn(Optional.of(driver));

        AmbulanceDriverHistory history = new AmbulanceDriverHistory();
        history.setAmbulanceId(ambulanceId);
        when(driverHistoryRepository.findByDriverIdAndAssignmentStatus(driverId, AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(history));

        when(currentLocationRepository.findById(ambulanceId)).thenReturn(Optional.empty());
        when(tripRepository.findByAmbulanceIdAndStatusIn(eq(ambulanceId), any())).thenReturn(List.of());

        LocationUpdateRequest req = LocationUpdateRequest.builder()
                .latitude(BigDecimal.valueOf(11.0168))
                .longitude(BigDecimal.valueOf(76.9558))
                .speed(BigDecimal.valueOf(42.5))
                .direction(BigDecimal.valueOf(120.0))
                .build();

        // Act
        locationService.updateLocation(driverUserId, req);

        // Assert
        verify(currentLocationRepository).save(any(AmbulanceCurrentLocation.class));
        verify(gpsHistoryRepository).save(any(AmbulanceGpsHistory.class));
        verifyNoInteractions(messagingTemplate);
    }

    @Test
    void testUpdateLocation_TerminalTrip_NoBroadcast() {
        // Arrange
        Driver driver = new Driver();
        driver.setDriverId(driverId);
        driver.setStatus(DriverStatus.ONLINE);
        when(driverRepository.findByUserId(driverUserId)).thenReturn(Optional.of(driver));

        AmbulanceDriverHistory history = new AmbulanceDriverHistory();
        history.setAmbulanceId(ambulanceId);
        when(driverHistoryRepository.findByDriverIdAndAssignmentStatus(driverId, AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(history));

        when(currentLocationRepository.findById(ambulanceId)).thenReturn(Optional.empty());
        when(tripRepository.findByAmbulanceIdAndStatusIn(eq(ambulanceId), any())).thenReturn(List.of());

        LocationUpdateRequest req = LocationUpdateRequest.builder()
                .latitude(BigDecimal.valueOf(11.0168))
                .longitude(BigDecimal.valueOf(76.9558))
                .speed(BigDecimal.valueOf(42.5))
                .direction(BigDecimal.valueOf(120.0))
                .build();

        // Act
        locationService.updateLocation(driverUserId, req);

        // Assert
        verify(currentLocationRepository).save(any(AmbulanceCurrentLocation.class));
        verify(gpsHistoryRepository).save(any(AmbulanceGpsHistory.class));
        verifyNoInteractions(messagingTemplate);
    }
}
