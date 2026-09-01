package com.lifeline.lifeline_service.emergency.service;

import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.emergency.dto.EmergencyRequest2;
import com.lifeline.lifeline_service.emergency.dto.EmergencyResponse;
import com.lifeline.lifeline_service.emergency.entity.EmergencyRequest;
import com.lifeline.lifeline_service.emergency.entity.EmergencyStatusHistory;
import com.lifeline.lifeline_service.emergency.enums.EmergencySeverity;
import com.lifeline.lifeline_service.emergency.enums.EmergencyStatus;
import com.lifeline.lifeline_service.emergency.enums.RequesterType;
import com.lifeline.lifeline_service.emergency.repository.EmergencyRequestRepository;
import com.lifeline.lifeline_service.emergency.repository.EmergencyStatusHistoryRepository;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.patient.entity.Patient;
import com.lifeline.lifeline_service.patient.repository.PatientRepository;
import com.lifeline.lifeline_service.trip.entity.Trip;
import com.lifeline.lifeline_service.trip.enums.TripStatus;
import com.lifeline.lifeline_service.trip.enums.AmbulanceAssignmentStatus;
import com.lifeline.lifeline_service.trip.enums.HospitalAssignmentStatus;
import com.lifeline.lifeline_service.trip.repository.TripRepository;
import com.lifeline.lifeline_service.trip.event.TripCreatedEvent;
import com.lifeline.lifeline_service.trip.enums.HospitalNetworkStatus;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.driver.repository.DriverRepository;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import org.springframework.security.access.AccessDeniedException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmergencyRequestService {

    private final EmergencyRequestRepository requestRepository;
    private final EmergencyStatusHistoryRepository statusHistoryRepository;
    private final PatientRepository patientRepository;
    private final TriageService triageService;
    private final TripRepository tripRepository;
    private final DriverRepository driverRepository;
    private final OrganizationRepository organizationRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public EmergencyResponse createRequest(Long userId, EmergencyRequest2 req) {
        // Resolve patientId from userId
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found for user: " + userId + ". Please create a profile first."));

        // Enforce DB CHECK: BYSTANDER/GUEST must have name+phone; PATIENT must not
        if (req.getRequesterType() == RequesterType.PATIENT) {
            if (req.getRequesterName() != null || req.getRequesterPhone() != null) {
                throw new BadRequestException("PATIENT requester must not supply requester_name or requester_phone");
            }
        } else {
            if (req.getRequesterName() == null || req.getRequesterPhone() == null) {
                throw new BadRequestException("BYSTANDER/GUEST requester must supply both requester_name and requester_phone");
            }
        }

        EmergencySeverity computedSeverity = triageService.calculate(req);

        EmergencyRequest entity = EmergencyRequest.builder()
                .patientId(patient.getPatientId())
                .requestedByUserId(userId)
                .requesterType(req.getRequesterType())
                .requesterName(req.getRequesterName())
                .requesterPhone(req.getRequesterPhone())
                .emergencyType(req.getEmergencyType())
                .severity(computedSeverity)
                .patientAgeAtRequest(req.getPatientAgeAtRequest())
                .isConscious(req.getIsConscious())
                .needsOxygen(req.getNeedsOxygen())
                .symptoms(req.getSymptoms())
                .pickupAddress(req.getPickupAddress())
                .pickupLat(req.getPickupLat())
                .pickupLng(req.getPickupLng())
                .status(EmergencyStatus.pending)
                .build();

        EmergencyRequest saved = requestRepository.save(entity);

        // Create a Trip for this EmergencyRequest
        String ticketCode = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Trip trip = Trip.builder()
                .requestId(saved.getRequestId())
                .patientId(saved.getPatientId())
                .ticketCode(ticketCode)
                .status(TripStatus.requested)
                .ambulanceAssignmentStatus(AmbulanceAssignmentStatus.SEARCHING)
                .hospitalAssignmentStatus(HospitalAssignmentStatus.SEARCHING)
                .reassignmentCount((byte) 0)
                .hospitalNetworkStatus(HospitalNetworkStatus.IN_NETWORK)
                .build();
        tripRepository.save(trip);

        // Write initial status history entry
        statusHistoryRepository.save(EmergencyStatusHistory.builder()
                .requestId(saved.getRequestId())
                .oldStatus(null)
                .newStatus(EmergencyStatus.pending.name())
                .remarks("Emergency request created")
                .build());

        // Publish event for transaction AFTER_COMMIT handling
        eventPublisher.publishEvent(new TripCreatedEvent(this, trip.getTripId(), saved.getRequestId()));

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public EmergencyResponse getById(String requestId) {
        EmergencyRequest emergency = findOrThrow(requestId);
        Long currentUserId = SecurityUtils.currentUserId();

        if (SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            return toResponse(emergency);
        }

        if (emergency.getRequestedByUserId() != null && emergency.getRequestedByUserId().equals(currentUserId)) {
            return toResponse(emergency);
        }

        java.util.Optional<Trip> tripOpt = tripRepository.findByRequestId(requestId);
        if (tripOpt.isPresent()) {
            Trip trip = tripOpt.get();
            
            var driverOpt = driverRepository.findByUserId(currentUserId);
            if (driverOpt.isPresent() && driverOpt.get().getDriverId().equals(trip.getDriverId())) {
                return toResponse(emergency);
            }
            
            var orgOpt = organizationRepository.findByUserId(currentUserId);
            if (orgOpt.isPresent()) {
                String orgId = orgOpt.get().getOrganizationId();
                if (orgId.equals(trip.getHospitalOrganizationId())) {
                    return toResponse(emergency);
                }
            }
        }

        throw new AccessDeniedException("Access denied: You do not have permission to view this emergency request.");
    }

    @Transactional(readOnly = true)
    public List<EmergencyResponse> getByPatient(Long userId) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found for user: " + userId));

        return requestRepository.findByPatientIdOrderByCreatedAtDesc(patient.getPatientId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmergencyResponse> getPending() {
        return requestRepository.findByStatusOrderByCreatedAtDesc(EmergencyStatus.pending)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------

    private EmergencyRequest findOrThrow(String requestId) {
        return requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Emergency request not found: " + requestId));
    }

    private EmergencyResponse toResponse(EmergencyRequest e) {
        EmergencyResponse.EmergencyResponseBuilder builder = EmergencyResponse.builder()
                .requestId(e.getRequestId())
                .emergencyRequestId(e.getRequestId())
                .patientId(e.getPatientId())
                .requestedByUserId(e.getRequestedByUserId())
                .requesterType(e.getRequesterType())
                .requesterName(e.getRequesterName())
                .requesterPhone(e.getRequesterPhone())
                .emergencyType(e.getEmergencyType())
                .severity(e.getSeverity())
                .patientAgeAtRequest(e.getPatientAgeAtRequest())
                .isConscious(e.getIsConscious())
                .needsOxygen(e.getNeedsOxygen())
                .symptoms(e.getSymptoms())
                .pickupAddress(e.getPickupAddress())
                .pickupLat(e.getPickupLat())
                .pickupLng(e.getPickupLng())
                .status(e.getStatus())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt());

        tripRepository.findByRequestId(e.getRequestId()).ifPresent(trip -> {
            builder.tripId(trip.getTripId())
                   .ticketCode(trip.getTicketCode())
                   .ambulanceAssignmentStatus(trip.getAmbulanceAssignmentStatus())
                   .hospitalAssignmentStatus(trip.getHospitalAssignmentStatus());
        });

        return builder.build();
    }
}
