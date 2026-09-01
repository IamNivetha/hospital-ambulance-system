package com.lifeline.lifeline_service.trip.service;

import com.lifeline.lifeline_service.ambulance.entity.Ambulance;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceRepository;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceServiceConfigRepository;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import com.lifeline.lifeline_service.organization.repository.NgoDetailRepository;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.driver.entity.Driver;
import com.lifeline.lifeline_service.driver.enums.DriverStatus;
import com.lifeline.lifeline_service.driver.repository.DriverRepository;
import com.lifeline.lifeline_service.ambulance.entity.AmbulanceCurrentLocation;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceCurrentLocationRepository;
import com.lifeline.lifeline_service.emergency.entity.EmergencyRequest;
import com.lifeline.lifeline_service.emergency.enums.EmergencyStatus;
import com.lifeline.lifeline_service.emergency.repository.EmergencyRequestRepository;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.trip.dto.TripCancelRequest;
import com.lifeline.lifeline_service.trip.dto.TripResponse;
import com.lifeline.lifeline_service.trip.dto.TripStatusUpdateRequest;
import com.lifeline.lifeline_service.trip.entity.Trip;
import com.lifeline.lifeline_service.trip.entity.TripCancellation;
import com.lifeline.lifeline_service.trip.entity.TripStatusHistory;
import com.lifeline.lifeline_service.trip.enums.ChangedByRole;
import com.lifeline.lifeline_service.trip.enums.TripStatus;
import com.lifeline.lifeline_service.trip.enums.AmbulanceAssignmentStatus;
import com.lifeline.lifeline_service.trip.enums.HospitalAssignmentStatus;
import com.lifeline.lifeline_service.trip.repository.TripCancellationRepository;
import com.lifeline.lifeline_service.trip.repository.TripRepository;
import com.lifeline.lifeline_service.trip.repository.TripStatusHistoryRepository;
import com.lifeline.lifeline_service.patient.repository.PatientRepository;
import com.lifeline.lifeline_service.trip.dto.PatientCancelTripRequest;
import com.lifeline.lifeline_service.emergency.entity.EmergencyCurrentLocation;
import com.lifeline.lifeline_service.emergency.repository.EmergencyCurrentLocationRepository;
import com.lifeline.lifeline_service.ambulance.client.AiRouteServiceClient;
import com.lifeline.lifeline_service.ambulance.dto.AiRouteOptimizationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import com.lifeline.lifeline_service.trip.repository.TripDispatchLogRepository;
import com.lifeline.lifeline_service.trip.entity.TripDispatchLog;
import com.lifeline.lifeline_service.trip.enums.DispatchEventType;
import com.lifeline.lifeline_service.trip.dto.DriverRejectRequest;
import com.lifeline.lifeline_service.trip.event.AmbulanceAssignedEvent;
import com.lifeline.lifeline_service.trip.event.TripCancelledEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import com.lifeline.lifeline_service.patient.entity.Patient;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripService {

    private final TripRepository tripRepository;
    private final TripStatusHistoryRepository statusHistoryRepository;
    private final TripCancellationRepository cancellationRepository;
    private final EmergencyRequestRepository emergencyRequestRepository;
    private final DriverRepository driverRepository;
    private final AmbulanceRepository ambulanceRepository;
    private final BedReservationService bedReservationService;
    private final PatientRepository patientRepository;
    private final TripDispatchLogRepository dispatchLogRepository;
    private final AmbulanceCurrentLocationRepository currentLocationRepository;
    private final EmergencyCurrentLocationRepository emergencyCurrentLocationRepository;
    private final AiRouteServiceClient aiRouteServiceClient;
    private final ApplicationEventPublisher eventPublisher;
    private final OrganizationRepository organizationRepository;
    private final NgoDetailRepository ngoDetailRepository;
    private final AmbulanceServiceConfigRepository ambulanceServiceConfigRepository;

    @Transactional
    public TripResponse dispatch(String requestId, String driverId, String ambulanceId,
                                 String hospitalOrganizationId, Long performedByUserId) {

        if (!SecurityUtils.hasRole("SYSTEM_ADMIN") && 
            !SecurityUtils.hasRole("AMBULANCE_PROVIDER") && 
            !SecurityUtils.hasRole("HOSPITAL_PROVIDER")) {
            throw new org.springframework.security.access.AccessDeniedException("Only admins or organization coordinators can dispatch trips.");
        }

        if (!SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            var coordinatorOrg = organizationRepository.findByUserId(performedByUserId)
                    .orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("You are not associated with any organization."));
            
            Driver driver = driverRepository.findById(driverId)
                    .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + driverId));
            
            Ambulance ambulance = ambulanceRepository.findById(ambulanceId)
                    .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + ambulanceId));
            
            if (!coordinatorOrg.getOrganizationId().equals(driver.getOrganizationId())) {
                throw new org.springframework.security.access.AccessDeniedException("Driver does not belong to your organization.");
            }
            if (!coordinatorOrg.getOrganizationId().equals(ambulance.getOrganizationId())) {
                throw new org.springframework.security.access.AccessDeniedException("Ambulance does not belong to your organization.");
            }
        }

        EmergencyRequest request = emergencyRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Emergency request not found: " + requestId));

        if (request.getStatus() != EmergencyStatus.pending) {
            throw new BadRequestException("Cannot dispatch — request is already " + request.getStatus());
        }

        if (tripRepository.findByRequestId(requestId).isPresent()) {
            throw new BadRequestException("A trip already exists for this emergency request");
        }

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + driverId));

        Ambulance ambulance = ambulanceRepository.findById(ambulanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + ambulanceId));

        String ticketCode = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Trip trip = Trip.builder()
                .requestId(requestId)
                .patientId(request.getPatientId())
                .driverId(driver.getDriverId())
                .ambulanceId(ambulance.getAmbulanceId())
                .hospitalOrganizationId(hospitalOrganizationId)
                .ticketCode(ticketCode)
                .status(TripStatus.assigned)
                .build();

        trip = tripRepository.save(trip);

        // Mark emergency as dispatched
        request.setStatus(EmergencyStatus.dispatched);
        emergencyRequestRepository.save(request);

        // Set driver BUSY
        driver.setStatus(DriverStatus.BUSY);
        driverRepository.save(driver);

        // Write first status history entry
        logStatusChange(trip.getTripId(), null, TripStatus.assigned,
                ChangedByRole.SYSTEM, performedByUserId.toString(), "Trip dispatched");

        return toResponse(trip);
    }    /**
     * Driver advances the trip through its lifecycle statuses.
     */
    @Transactional
    public TripResponse updateStatus(String tripId, TripStatusUpdateRequest req,
                                     Long performedByUserId, ChangedByRole role) {
        Trip trip = findOrThrow(tripId);
        TripStatus oldStatus = trip.getStatus();

        // 1. Enforce BOLA / driver ownership check
        if (role == ChangedByRole.DRIVER) {
            Driver driver = driverRepository.findByUserId(performedByUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found"));
            if (!driver.getDriverId().equals(trip.getDriverId())) {
                throw new org.springframework.security.access.AccessDeniedException("You do not have permission to update this trip.");
            }
        }

        // 2. Validate state transition
        validateStatusTransition(oldStatus, req.getNewStatus());

        trip.setStatus(req.getNewStatus());

        if (req.getNewStatus() == TripStatus.assigned) {
            Driver driver = driverRepository.findByUserId(performedByUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found"));
            if (trip.getAmbulanceAssignmentStatus() != AmbulanceAssignmentStatus.OFFERED) {
                throw new BadRequestException("This trip is not offered to you anymore or has expired.");
            }
            trip.setAmbulanceAssignmentStatus(AmbulanceAssignmentStatus.ASSIGNED);
            trip.setAcceptedAt(LocalDateTime.now());

            // Set driver status to BUSY
            driver.setStatus(DriverStatus.BUSY);
            driverRepository.save(driver);

            // Log acceptance in dispatch log
            TripDispatchLog logEntry = TripDispatchLog.builder()
                    .tripId(tripId)
                    .driverId(driver.getDriverId())
                    .attemptNumber((byte) (dispatchLogRepository.countByTripId(tripId) + 1))
                    .eventType(DispatchEventType.accepted)
                    .build();
            dispatchLogRepository.save(logEntry);

            eventPublisher.publishEvent(new AmbulanceAssignedEvent(this, tripId, driver.getDriverId(), trip.getAmbulanceId()));
        }

        // 3. Authority Fare Calculation
        if (req.getNewStatus() == TripStatus.handed_over || req.getNewStatus() == TripStatus.payment_pending || req.getNewStatus() == TripStatus.completed) {
            if (trip.getFareAmount() == null) {
                trip.setFareAmount(calculateTripFare(trip));
            }
        }

        if (req.getNewStatus() == TripStatus.completed) {
            trip.setCompletedAt(LocalDateTime.now());
            // Release driver back to ONLINE
            if (trip.getDriverId() != null) {
                driverRepository.findById(trip.getDriverId()).ifPresent(d -> {
                    d.setStatus(DriverStatus.ONLINE);
                    driverRepository.save(d);
                });
            }
            // Mark emergency as resolved
            emergencyRequestRepository.findById(trip.getRequestId()).ifPresent(e -> {
                e.setStatus(EmergencyStatus.resolved);
                emergencyRequestRepository.save(e);
            });
            // Clean up patient live location from database
            cleanUpLiveLocation(trip.getRequestId());
        }

        trip = tripRepository.save(trip);
        logStatusChange(tripId, oldStatus, req.getNewStatus(), role,
                performedByUserId.toString(), req.getRemarks());

        return toResponse(trip);
    }

    @Transactional
    public TripResponse cancelTrip(String tripId, TripCancelRequest req,
                                   Long driverUserId) {
        Trip trip = findOrThrow(tripId);

        if (trip.getStatus() == TripStatus.completed || trip.getStatus() == TripStatus.cancelled) {
            throw new BadRequestException("Trip is already in a terminal state: " + trip.getStatus());
        }

        Driver driver = driverRepository.findByUserId(driverUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found"));

        if (!driver.getDriverId().equals(trip.getDriverId())) {
            throw new org.springframework.security.access.AccessDeniedException("You do not have permission to cancel this trip.");
        }

        TripStatus oldStatus = trip.getStatus();
        trip.setStatus(TripStatus.cancelled);
        trip = tripRepository.save(trip);

        cancellationRepository.save(TripCancellation.builder()
                .tripId(tripId)
                .driverId(driver.getDriverId())
                .reason(req.getReason())
                .reasonDetail(req.getReasonDetail())
                .build());

        // Release hospital bed reservation if any exists
        try {
            com.lifeline.lifeline_service.trip.dto.BedReleaseRequest releaseReq = com.lifeline.lifeline_service.trip.dto.BedReleaseRequest.builder()
                    .tripId(tripId)
                    .releaseReason("Cancelled during offer phase: " + req.getReason() + " - " + req.getReasonDetail())
                    .build();
            bedReservationService.releaseBed(releaseReq);
        } catch (Exception ex) {
            // ignore if no active reservation
        }

        // Release driver back to ONLINE
        driver.setStatus(DriverStatus.ONLINE);
        driverRepository.save(driver);

        // Mark emergency back to pending so it can be re-dispatched
        emergencyRequestRepository.findById(trip.getRequestId()).ifPresent(e -> {
            e.setStatus(EmergencyStatus.pending);
            emergencyRequestRepository.save(e);
        });

        // Clean up patient live location from database
        cleanUpLiveLocation(trip.getRequestId());

        logStatusChange(tripId, oldStatus, TripStatus.cancelled,
                ChangedByRole.DRIVER, driver.getDriverId(), req.getReasonDetail());

        return toResponse(trip);
    }

    @Transactional(readOnly = true)
    public TripResponse getTrip(String tripId) {
        Trip trip = findOrThrow(tripId);
        Long userId = SecurityUtils.currentUserId();
        
        if (SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            return toResponse(trip);
        }
        
        // Patient ownership check
        Patient patient = patientRepository.findByUserId(userId).orElse(null);
        if (patient != null && patient.getPatientId().equals(trip.getPatientId())) {
            return toResponse(trip);
        }
        
        // Driver ownership check
        Driver driver = driverRepository.findByUserId(userId).orElse(null);
        if (driver != null && driver.getDriverId().equals(trip.getDriverId())) {
            return toResponse(trip);
        }
        
        // Hospital / Ambulance provider ownership check
        Optional<com.lifeline.lifeline_service.organization.entity.Organization> orgOpt = organizationRepository.findByUserId(userId);
        if (orgOpt.isPresent()) {
            String orgId = orgOpt.get().getOrganizationId();
            if (orgId.equals(trip.getHospitalOrganizationId())) {
                return toResponse(trip);
            }
            if (trip.getAmbulanceId() != null) {
                Ambulance ambulance = ambulanceRepository.findById(trip.getAmbulanceId()).orElse(null);
                if (ambulance != null && orgId.equals(ambulance.getOrganizationId())) {
                    return toResponse(trip);
                }
            }
        }
        
        throw new org.springframework.security.access.AccessDeniedException("You do not have permission to view this trip.");
    }

    @Transactional(readOnly = true)
    public List<TripResponse> getMyTrips(Long driverUserId) {
        Driver driver = driverRepository.findByUserId(driverUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found"));
        return tripRepository.findByDriverIdOrderByCreatedAtDesc(driver.getDriverId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------

    private void logStatusChange(String tripId, TripStatus oldStatus, TripStatus newStatus,
                                  ChangedByRole role, String changedById, String remarks) {
        statusHistoryRepository.save(TripStatusHistory.builder()
                .tripId(tripId)
                .oldStatus(oldStatus != null ? oldStatus.name() : null)
                .newStatus(newStatus.name())
                .changedByRole(role)
                .changedById(changedById)
                .remarks(remarks)
                .build());
    }

    private Trip findOrThrow(String tripId) {
        return tripRepository.findById(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found: " + tripId));
    }

    private TripResponse toResponse(Trip t) {
        return TripResponse.builder()
                .tripId(t.getTripId())
                .ticketCode(t.getTicketCode())
                .requestId(t.getRequestId())
                .patientId(t.getPatientId())
                .driverId(t.getDriverId())
                .ambulanceId(t.getAmbulanceId())
                .hospitalOrganizationId(t.getHospitalOrganizationId())
                .hospitalNetworkStatus(t.getHospitalNetworkStatus())
                .externalHospitalName(t.getExternalHospitalName())
                .externalHospitalAddress(t.getExternalHospitalAddress())
                .externalHospitalPhone(t.getExternalHospitalPhone())
                .reassignmentCount(t.getReassignmentCount())
                .status(t.getStatus())
                .ambulanceAssignmentStatus(t.getAmbulanceAssignmentStatus())
                .hospitalAssignmentStatus(t.getHospitalAssignmentStatus())
                .fareAmount(t.getFareAmount())
                .createdAt(t.getCreatedAt())
                .acceptedAt(t.getAcceptedAt())
                .completedAt(t.getCompletedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }

    @Transactional
    public TripResponse cancelTripByPatient(String tripId, PatientCancelTripRequest req, Long userId) {
        Trip trip = findOrThrow(tripId);

        if (trip.getStatus() == TripStatus.completed || trip.getStatus() == TripStatus.cancelled) {
            throw new BadRequestException("Trip is already in a terminal state: " + trip.getStatus());
        }

        com.lifeline.lifeline_service.patient.entity.Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
        if (!patient.getPatientId().equals(trip.getPatientId())) {
            throw new AccessDeniedException("You do not have permission to cancel this trip");
        }

        TripStatus oldStatus = trip.getStatus();
        trip.setStatus(TripStatus.cancelled);
        trip.setAmbulanceAssignmentStatus(AmbulanceAssignmentStatus.CANCELLED);
        trip.setHospitalAssignmentStatus(HospitalAssignmentStatus.CANCELLED);
        trip = tripRepository.save(trip);

        // Independent Branch 1: Clean up hospital reservation if any
        try {
            com.lifeline.lifeline_service.trip.dto.BedReleaseRequest releaseReq = com.lifeline.lifeline_service.trip.dto.BedReleaseRequest.builder()
                    .tripId(tripId)
                    .releaseReason("Cancelled by patient: " + req.getReason() + " - " + req.getReasonDetail())
                    .build();
            bedReservationService.releaseBed(releaseReq);
        } catch (Exception ex) {
            // ignore if no active reservation/lock
        }

        // Independent Branch 2: Clean up assigned driver and ambulance if any
        if (trip.getDriverId() != null) {
            driverRepository.findById(trip.getDriverId()).ifPresent(d -> {
                d.setStatus(DriverStatus.ONLINE);
                driverRepository.save(d);
            });
        }

        if (trip.getAmbulanceId() != null) {
            ambulanceRepository.findById(trip.getAmbulanceId()).ifPresent(a -> {
                a.setStatus(com.lifeline.lifeline_service.ambulance.enums.AmbulanceStatus.available);
                ambulanceRepository.save(a);
            });
        }

        // Independent Branch 3: Cancel emergency request
        emergencyRequestRepository.findById(trip.getRequestId()).ifPresent(e -> {
            e.setStatus(EmergencyStatus.cancelled);
            emergencyRequestRepository.save(e);
        });

        // Clean up patient live location from database
        cleanUpLiveLocation(trip.getRequestId());

        logStatusChange(tripId, oldStatus, TripStatus.cancelled,
                ChangedByRole.SYSTEM, String.valueOf(patient.getPatientId()),
                "Cancelled by patient: " + req.getReason() + (req.getReasonDetail() != null ? " - " + req.getReasonDetail() : ""));

        eventPublisher.publishEvent(new TripCancelledEvent(this, tripId, "Patient cancelled: " + req.getReason() + " - " + req.getReasonDetail()));

        return toResponse(trip);
    }

    @Transactional
    public TripResponse rejectTrip(String tripId, DriverRejectRequest req, Long userId) {
        Driver driver = driverRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found for user: " + userId));

        Trip trip = tripRepository.findByIdForUpdate(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found: " + tripId));

        if (!driver.getDriverId().equals(trip.getDriverId())) {
            throw new AccessDeniedException("You are not the driver assigned to this trip: " + tripId);
        }

        if (trip.getAmbulanceAssignmentStatus() != AmbulanceAssignmentStatus.OFFERED) {
            throw new BadRequestException("Trip is not currently offered to you.");
        }

        // Create reject dispatch log
        TripDispatchLog logEntry = TripDispatchLog.builder()
                .tripId(tripId)
                .driverId(driver.getDriverId())
                .attemptNumber((byte) (dispatchLogRepository.countByTripId(tripId) + 1))
                .eventType(DispatchEventType.rejected)
                .reasonChip(req.getReasonChip())
                .reasonDetail(req.getReasonDetail())
                .build();
        dispatchLogRepository.save(logEntry);

        // Reset trip assignment status and clear driver details
        trip.setDriverId(null);
        trip.setAmbulanceId(null);
        trip.setAmbulanceAssignmentStatus(AmbulanceAssignmentStatus.SEARCHING);
        trip = tripRepository.save(trip);

        return toResponse(trip);
    }

    @Transactional
    public void recordContactAttempt(String tripId, Long userId) {
        Driver driver = driverRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found"));

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found"));

        if (!driver.getDriverId().equals(trip.getDriverId())) {
            throw new AccessDeniedException("You are not the driver assigned to this trip");
        }

        if (trip.getStatus() == TripStatus.completed || trip.getStatus() == TripStatus.cancelled) {
            throw new BadRequestException("Trip is already in a terminal state");
        }

        trip.setContactAttempted(true);
        tripRepository.save(trip);
    }

    @Transactional
    public TripResponse driverCancel(String tripId, TripCancelRequest req, Long userId) {
        Driver driver = driverRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found"));

        Trip trip = tripRepository.findByIdForUpdate(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found"));

        if (!driver.getDriverId().equals(trip.getDriverId())) {
            throw new AccessDeniedException("You are not the driver assigned to this trip");
        }

        if (trip.getStatus() == TripStatus.completed || trip.getStatus() == TripStatus.cancelled) {
            throw new BadRequestException("Trip is already in a terminal state: " + trip.getStatus());
        }

        if (trip.getStatus() != TripStatus.arrived_patient) {
            throw new BadRequestException("You can only cancel the trip after reaching the patient (status must be arrived_patient).");
        }

        // Proximity check: Must be within 50 meters
        EmergencyRequest emergency = emergencyRequestRepository.findById(trip.getRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Emergency request not found"));

        if (trip.getAmbulanceId() == null) {
            throw new BadRequestException("No ambulance assigned to this trip.");
        }

        AmbulanceCurrentLocation loc = currentLocationRepository.findById(trip.getAmbulanceId())
                .orElseThrow(() -> new BadRequestException("No current location found for ambulance."));

        double distKm = calculateDistance(emergency.getPickupLat(), emergency.getPickupLng(), loc.getLatitude(), loc.getLongitude());
        if (distKm > 0.05) { // 50 meters
            throw new BadRequestException("Ambulance coordinates must be within 50 meters of the emergency pickup location (current distance is " + String.format("%.2f", distKm * 1000) + " meters).");
        }

        // Contact attempt check
        if (!Boolean.TRUE.equals(trip.getContactAttempted())) {
            throw new BadRequestException("A contact attempt must be recorded before cancelling.");
        }

        TripStatus oldStatus = trip.getStatus();
        trip.setStatus(TripStatus.cancelled);
        trip.setAmbulanceAssignmentStatus(AmbulanceAssignmentStatus.CANCELLED);
        trip.setHospitalAssignmentStatus(HospitalAssignmentStatus.CANCELLED);
        trip = tripRepository.save(trip);

        // Release hospital bed reservation if any exists
        try {
            com.lifeline.lifeline_service.trip.dto.BedReleaseRequest releaseReq = com.lifeline.lifeline_service.trip.dto.BedReleaseRequest.builder()
                    .tripId(tripId)
                    .releaseReason("Driver cancelled: " + req.getReason() + " - " + req.getReasonDetail())
                    .build();
            bedReservationService.releaseBed(releaseReq);
        } catch (Exception ex) {
            // ignore if no active reservation
        }

        // Release driver back to ONLINE
        driver.setStatus(DriverStatus.ONLINE);
        driverRepository.save(driver);

        // Release ambulance back to available
        ambulanceRepository.findById(trip.getAmbulanceId()).ifPresent(a -> {
            a.setStatus(com.lifeline.lifeline_service.ambulance.enums.AmbulanceStatus.available);
            ambulanceRepository.save(a);
        });

        // Cancel emergency request
        emergencyRequestRepository.findById(trip.getRequestId()).ifPresent(e -> {
            e.setStatus(EmergencyStatus.cancelled);
            emergencyRequestRepository.save(e);
        });

        // Clean up patient live location from database
        cleanUpLiveLocation(trip.getRequestId());

        // Create cancellation audit record
        TripCancellation cancellation = TripCancellation.builder()
                .tripId(tripId)
                .driverId(driver.getDriverId())
                .reason(req.getReason())
                .reasonDetail(req.getReasonDetail())
                .build();
        cancellationRepository.save(cancellation);

        logStatusChange(tripId, oldStatus, TripStatus.cancelled,
                ChangedByRole.DRIVER, driver.getDriverId(),
                "Driver cancelled: " + req.getReason() + (req.getReasonDetail() != null ? " - " + req.getReasonDetail() : ""));

        eventPublisher.publishEvent(new TripCancelledEvent(this, tripId, "Driver cancelled: " + req.getReason() + " - " + req.getReasonDetail()));

        return toResponse(trip);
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

    @Transactional(readOnly = true)
    public AiRouteOptimizationResponse getActiveTripRoute(String tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found: " + tripId));

        if (trip.getAmbulanceId() == null) {
            throw new BadRequestException("No ambulance assigned to this trip yet.");
        }

        AmbulanceCurrentLocation driverLoc = currentLocationRepository.findById(trip.getAmbulanceId())
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance current location details not found for: " + trip.getAmbulanceId()));

        if (driverLoc.getLatitude() == null || driverLoc.getLongitude() == null) {
            throw new BadRequestException("Ambulance location coordinates are invalid.");
        }

        BigDecimal patientLat;
        BigDecimal patientLng;

        EmergencyRequest req = emergencyRequestRepository.findById(trip.getRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Emergency details not found for: " + trip.getRequestId()));

        EmergencyCurrentLocation patientLoc = emergencyCurrentLocationRepository.findById(trip.getRequestId()).orElse(null);
        if (patientLoc != null && patientLoc.getLatitude() != null && patientLoc.getLongitude() != null) {
            patientLat = patientLoc.getLatitude();
            patientLng = patientLoc.getLongitude();
        } else {
            patientLat = req.getPickupLat();
            patientLng = req.getPickupLng();
        }

        if (patientLat == null || patientLng == null) {
            throw new BadRequestException("Patient location coordinates are invalid.");
        }

        return aiRouteServiceClient.calculateRoute(
                driverLoc.getLatitude(), driverLoc.getLongitude(),
                patientLat, patientLng
        );
    }

    private void cleanUpLiveLocation(String requestId) {
        try {
            if (emergencyCurrentLocationRepository.existsById(requestId)) {
                emergencyCurrentLocationRepository.deleteById(requestId);
                log.info("Successfully cleaned up live location for emergency request {}", requestId);
            }
        } catch (Exception e) {
            log.error("Failed to clean up live location for emergency request {}: {}", requestId, e.getMessage());
        }
    }

    public BigDecimal calculateTripFare(Trip trip) {
        Ambulance ambulance = ambulanceRepository.findById(trip.getAmbulanceId()).orElse(null);
        if (ambulance == null) {
            return BigDecimal.valueOf(500.00); // default fallback
        }
        com.lifeline.lifeline_service.organization.entity.Organization org = organizationRepository.findById(ambulance.getOrganizationId()).orElse(null);
        if (org == null) {
            return BigDecimal.valueOf(500.00);
        }
        if (ngoDetailRepository.existsByOrganizationId(org.getOrganizationId())) {
            return BigDecimal.ZERO; // NGO free trips
        }

        var configOpt = ambulanceServiceConfigRepository.findByOrganizationId(org.getOrganizationId());
        BigDecimal baseFare = BigDecimal.valueOf(500.00);
        BigDecimal perKmCharge = BigDecimal.valueOf(15.00);
        if (configOpt.isPresent()) {
            var config = configOpt.get();
            if (config.getBaseFare() != null) baseFare = config.getBaseFare();
            if (config.getPerKmCharge() != null) perKmCharge = config.getPerKmCharge();
        }

        EmergencyRequest emergency = emergencyRequestRepository.findById(trip.getRequestId()).orElse(null);
        if (emergency == null) {
            return baseFare;
        }

        double distanceKm = 0.0;
        if (trip.getHospitalOrganizationId() != null) {
            com.lifeline.lifeline_service.organization.entity.Organization hospital = organizationRepository.findById(trip.getHospitalOrganizationId()).orElse(null);
            if (hospital != null && hospital.getLatitude() != null && hospital.getLongitude() != null) {
                distanceKm = calculateDistance(
                        emergency.getPickupLat(), emergency.getPickupLng(),
                        hospital.getLatitude(), hospital.getLongitude()
                );
            }
        }

        BigDecimal distanceFare = perKmCharge.multiply(BigDecimal.valueOf(distanceKm));
        BigDecimal finalFare = baseFare.add(distanceFare);

        if (configOpt.isPresent()) {
            var config = configOpt.get();
            if (Boolean.TRUE.equals(emergency.getNeedsOxygen()) && config.getOxygenEquipmentCharge() != null) {
                finalFare = finalFare.add(config.getOxygenEquipmentCharge());
            }
            if (String.valueOf(emergency.getSeverity()).toLowerCase().contains("critical") && config.getVentilatorEquipmentCharge() != null) {
                finalFare = finalFare.add(config.getVentilatorEquipmentCharge());
            }
        }

        return finalFare.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private void validateStatusTransition(TripStatus oldStatus, TripStatus newStatus) {
        if (oldStatus == newStatus) {
            return;
        }
        if (oldStatus == TripStatus.completed || oldStatus == TripStatus.cancelled) {
            throw new BadRequestException("Trip is already in a terminal state: " + oldStatus);
        }
        
        boolean valid = false;
        switch (oldStatus) {
            case requested:
                valid = (newStatus == TripStatus.assigned || newStatus == TripStatus.cancelled);
                break;
            case assigned:
                valid = (newStatus == TripStatus.en_route_patient || newStatus == TripStatus.cancelled);
                break;
            case en_route_patient:
                valid = (newStatus == TripStatus.arrived_patient || newStatus == TripStatus.cancelled);
                break;
            case arrived_patient:
                valid = (newStatus == TripStatus.patient_onboard || newStatus == TripStatus.cancelled);
                break;
            case patient_onboard:
                valid = (newStatus == TripStatus.en_route_hospital || newStatus == TripStatus.cancelled);
                break;
            case en_route_hospital:
                valid = (newStatus == TripStatus.arrived_hospital || newStatus == TripStatus.cancelled);
                break;
            case arrived_hospital:
                valid = (newStatus == TripStatus.handed_over || newStatus == TripStatus.cancelled);
                break;
            case handed_over:
                valid = (newStatus == TripStatus.payment_pending || newStatus == TripStatus.completed || newStatus == TripStatus.cancelled);
                break;
            case payment_pending:
                valid = (newStatus == TripStatus.completed || newStatus == TripStatus.cancelled);
                break;
        }
        
        if (!valid) {
            throw new BadRequestException("Invalid status transition from " + oldStatus + " to " + newStatus);
        }
    }
}
