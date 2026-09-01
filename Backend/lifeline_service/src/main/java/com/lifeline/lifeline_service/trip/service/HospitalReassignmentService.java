package com.lifeline.lifeline_service.trip.service;

import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.emergency.entity.EmergencyRequest;
import com.lifeline.lifeline_service.emergency.repository.EmergencyRequestRepository;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.hospital.enums.WardType;
import com.lifeline.lifeline_service.hospital.repository.HospitalBedAvailabilityRepository;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.organization.enums.OrgVerificationStatus;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import com.lifeline.lifeline_service.patient.entity.Patient;
import com.lifeline.lifeline_service.patient.repository.PatientRepository;
import com.lifeline.lifeline_service.trip.dto.*;
import com.lifeline.lifeline_service.trip.entity.BedReservation;
import com.lifeline.lifeline_service.trip.entity.Trip;
import com.lifeline.lifeline_service.trip.entity.TripHospitalReassignment;
import com.lifeline.lifeline_service.trip.enums.BedReservationStatus;
import com.lifeline.lifeline_service.trip.enums.HospitalNetworkStatus;
import com.lifeline.lifeline_service.trip.enums.HospitalAssignmentStatus;
import com.lifeline.lifeline_service.trip.enums.ReassignedByRole;
import com.lifeline.lifeline_service.trip.enums.ReassignmentType;
import com.lifeline.lifeline_service.trip.enums.TripStatus;
import com.lifeline.lifeline_service.trip.repository.BedReservationRepository;
import com.lifeline.lifeline_service.trip.repository.TripHospitalReassignmentRepository;
import com.lifeline.lifeline_service.trip.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class HospitalReassignmentService {

    private final TripRepository tripRepository;
    private final TripHospitalReassignmentRepository reassignmentRepository;
    private final BedReservationRepository reservationRepository;
    private final BedReservationService bedReservationService;
    private final PatientRepository patientRepository;
    private final EmergencyRequestRepository emergencyRequestRepository;
    private final OrganizationRepository organizationRepository;
    private final HospitalBedAvailabilityRepository bedAvailabilityRepository;

    @Transactional(readOnly = true)
    public List<HospitalOption> getHospitalOptions(Long userId, String tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found: " + tripId));

        validatePatientOwnership(userId, trip);

        EmergencyRequest emergencyRequest = emergencyRequestRepository.findById(trip.getRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Emergency request not found: " + trip.getRequestId()));

        WardType wardType = WardType.emergency;
        Optional<BedReservation> activeRes = reservationRepository.findByTripIdAndStatus(tripId, BedReservationStatus.locked);
        if (activeRes.isPresent()) {
            wardType = activeRes.get().getWardType();
        }

        List<Organization> hospitals = organizationRepository.findByOrgType(OrgType.hospital);
        List<HospitalOption> options = new ArrayList<>();

        for (Organization hospital : hospitals) {
            if (hospital.getVerificationStatus() != OrgVerificationStatus.approved) {
                continue;
            }

            var availabilityOpt = bedAvailabilityRepository.findByOrganizationIdAndWardType(
                    hospital.getOrganizationId(), wardType);

            if (availabilityOpt.isPresent() && availabilityOpt.get().getAvailableCount() != null && availabilityOpt.get().getAvailableCount() > 0) {
                double distance = calculateDistance(
                        emergencyRequest.getPickupLat(),
                        emergencyRequest.getPickupLng(),
                        hospital.getLatitude(),
                        hospital.getLongitude()
                );

                options.add(HospitalOption.builder()
                        .organizationId(hospital.getOrganizationId())
                        .name(hospital.getName())
                        .hospitalType(hospital.getHospitalType() != null ? hospital.getHospitalType().name() : null)
                        .hospitalSpecialization(hospital.getHospitalSpecialization())
                        .primaryPhone(hospital.getPrimaryPhone())
                        .addressLine1(hospital.getAddressLine1())
                        .city(hospital.getCity())
                        .latitude(hospital.getLatitude())
                        .longitude(hospital.getLongitude())
                        .distanceKm(distance)
                        .availableBeds(availabilityOpt.get().getAvailableCount())
                        .build());
            }
        }

        options.sort(Comparator.comparingDouble(HospitalOption::getDistanceKm));
        return options;
    }

    @Transactional
    public TripHospitalReassignmentResponse changeHospital(Long userId, String tripId, HospitalChangeRequest request) {
        Trip trip = tripRepository.findByIdForUpdate(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found: " + tripId));

        validatePatientOwnership(userId, trip);

        if (trip.getStatus() == TripStatus.completed || trip.getStatus() == TripStatus.cancelled) {
            throw new BadRequestException("Trip is in a terminal state: " + trip.getStatus());
        }

        if (trip.getReassignmentCount() >= 1) {
            throw new BadRequestException("Hospital can only be changed once per trip");
        }

        String oldHospitalId = trip.getHospitalOrganizationId();

        BedReassignRequest reassignReq = BedReassignRequest.builder()
                .tripId(tripId)
                .newOrganizationId(request.getNewOrganizationId())
                .wardType(request.getWardType())
                .reason(request.getReason())
                .build();
        bedReservationService.reassignHospital(reassignReq);

        trip.setHospitalOrganizationId(request.getNewOrganizationId());
        trip.setHospitalNetworkStatus(HospitalNetworkStatus.IN_NETWORK);
        trip.setHospitalAssignmentStatus(HospitalAssignmentStatus.RESERVED);
        trip.setExternalHospitalName(null);
        trip.setExternalHospitalAddress(null);
        trip.setExternalHospitalPhone(null);

        int reassignmentNumber = trip.getReassignmentCount() + 1;
        trip.setReassignmentCount((byte) reassignmentNumber);
        tripRepository.save(trip);

        TripHospitalReassignment reassignment = TripHospitalReassignment.builder()
                .tripId(tripId)
                .reassignmentNumber(reassignmentNumber)
                .previousHospitalId(oldHospitalId)
                .newHospitalId(request.getNewOrganizationId())
                .reason(request.getReason() != null ? request.getReason() : "Platform hospital change")
                .reassignedByRole(ReassignedByRole.SYSTEM)
                .reassignedById(String.valueOf(userId))
                .reassignmentType(ReassignmentType.PLATFORM_HOSPITAL_CHANGE)
                .build();

        return toResponse(reassignmentRepository.save(reassignment));
    }

    @Transactional
    public TripHospitalReassignmentResponse cancelHospitalReservation(Long userId, String tripId, HospitalCancelReservationRequest request) {
        Trip trip = tripRepository.findByIdForUpdate(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found: " + tripId));

        validatePatientOwnership(userId, trip);

        if (trip.getStatus() == TripStatus.completed || trip.getStatus() == TripStatus.cancelled) {
            throw new BadRequestException("Trip is in a terminal state: " + trip.getStatus());
        }

        if (trip.getReassignmentCount() >= 1) {
            throw new BadRequestException("Hospital destination can only be modified once per trip");
        }

        String oldHospitalId = trip.getHospitalOrganizationId();

        BedReleaseRequest releaseReq = BedReleaseRequest.builder()
                .tripId(tripId)
                .releaseReason("Cancelled to go out of network: " + request.getReason())
                .build();
        bedReservationService.releaseBed(releaseReq);

        trip.setHospitalOrganizationId(null);
        trip.setHospitalNetworkStatus(HospitalNetworkStatus.OUT_OF_NETWORK);
        trip.setHospitalAssignmentStatus(HospitalAssignmentStatus.OUT_OF_NETWORK);
        trip.setExternalHospitalName(request.getExternalHospitalName());
        trip.setExternalHospitalAddress(request.getExternalHospitalAddress());
        trip.setExternalHospitalPhone(request.getExternalHospitalPhone());

        int reassignmentNumber = trip.getReassignmentCount() + 1;
        trip.setReassignmentCount((byte) reassignmentNumber);
        tripRepository.save(trip);

        TripHospitalReassignment reassignment = TripHospitalReassignment.builder()
                .tripId(tripId)
                .reassignmentNumber(reassignmentNumber)
                .previousHospitalId(oldHospitalId)
                .newHospitalId(null)
                .reason(request.getReason())
                .reassignedByRole(ReassignedByRole.SYSTEM)
                .reassignedById(String.valueOf(userId))
                .reassignmentType(ReassignmentType.OUT_OF_NETWORK)
                .externalHospitalName(request.getExternalHospitalName())
                .externalHospitalAddress(request.getExternalHospitalAddress())
                .build();

        return toResponse(reassignmentRepository.save(reassignment));
    }

    private void validatePatientOwnership(Long userId, Trip trip) {
        if (SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            return;
        }

        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));

        if (!patient.getPatientId().equals(trip.getPatientId())) {
            throw new AccessDeniedException("You do not have permission to view or manage this trip");
        }
    }

    private double calculateDistance(BigDecimal lat1, BigDecimal lng1, BigDecimal lat2, BigDecimal lng2) {
        if (lat1 == null || lng1 == null || lat2 == null || lng2 == null) {
            return 0.0;
        }
        double earthRadius = 6371.0;
        double dLat = Math.toRadians(lat2.doubleValue() - lat1.doubleValue());
        double dLng = Math.toRadians(lng2.doubleValue() - lng1.doubleValue());
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1.doubleValue())) * Math.cos(Math.toRadians(lat2.doubleValue())) *
                   Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }

    private TripHospitalReassignmentResponse toResponse(TripHospitalReassignment r) {
        return TripHospitalReassignmentResponse.builder()
                .reassignmentId(r.getReassignmentId())
                .tripId(r.getTripId())
                .reassignmentNumber(r.getReassignmentNumber())
                .previousHospitalId(r.getPreviousHospitalId())
                .newHospitalId(r.getNewHospitalId())
                .reason(r.getReason())
                .originalEtaMinutes(r.getOriginalEtaMinutes())
                .newEtaMinutes(r.getNewEtaMinutes())
                .etaDeltaMinutes(r.getEtaDeltaMinutes())
                .icuAvailableAtNew(r.getIcuAvailableAtNew())
                .patientConfirmed(r.isPatientConfirmed())
                .reassignedByRole(r.getReassignedByRole())
                .reassignedById(r.getReassignedById())
                .reassignmentType(r.getReassignmentType())
                .externalHospitalName(r.getExternalHospitalName())
                .externalHospitalAddress(r.getExternalHospitalAddress())
                .reassignedAt(r.getReassignedAt())
                .build();
    }
}
