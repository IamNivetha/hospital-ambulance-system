package com.lifeline.lifeline_service.emergency.service;

import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.driver.entity.Driver;
import com.lifeline.lifeline_service.driver.repository.DriverRepository;
import com.lifeline.lifeline_service.emergency.dto.EmergencyLocationUpdateRequest;
import com.lifeline.lifeline_service.emergency.dto.EmergencyLocationResponse;
import com.lifeline.lifeline_service.emergency.entity.EmergencyCurrentLocation;
import com.lifeline.lifeline_service.emergency.entity.EmergencyRequest;
import com.lifeline.lifeline_service.emergency.repository.EmergencyCurrentLocationRepository;
import com.lifeline.lifeline_service.emergency.repository.EmergencyRequestRepository;
import com.lifeline.lifeline_service.patient.entity.Patient;
import com.lifeline.lifeline_service.patient.repository.PatientRepository;
import com.lifeline.lifeline_service.trip.entity.Trip;
import com.lifeline.lifeline_service.trip.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EmergencyLocationService {

    private final EmergencyCurrentLocationRepository locationRepository;
    private final EmergencyRequestRepository requestRepository;
    private final PatientRepository patientRepository;
    private final DriverRepository driverRepository;
    private final TripRepository tripRepository;

    @Transactional
    public EmergencyLocationResponse updateLocation(Long userId, String requestId, EmergencyLocationUpdateRequest request) {
        EmergencyRequest emergencyRequest = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Emergency request not found: " + requestId));

        validateUpdatePermission(userId, emergencyRequest);

        EmergencyCurrentLocation location = locationRepository.findById(requestId)
                .orElse(EmergencyCurrentLocation.builder().requestId(requestId).build());

        location.setLatitude(request.getLatitude());
        location.setLongitude(request.getLongitude());

        return toResponse(locationRepository.save(location));
    }

    @Transactional(readOnly = true)
    public EmergencyLocationResponse getLocation(Long userId, String requestId) {
        EmergencyRequest emergencyRequest = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Emergency request not found: " + requestId));

        validateReadPermission(userId, emergencyRequest);

        EmergencyCurrentLocation location = locationRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Location details not found for request: " + requestId));

        return toResponse(location);
    }

    private void validateUpdatePermission(Long userId, EmergencyRequest request) {
        if (SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            return;
        }

        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new AccessDeniedException("Only patient or system admin can update this location"));

        if (!patient.getPatientId().equals(request.getPatientId())) {
            throw new AccessDeniedException("You are not authorized to update this emergency location");
        }
    }

    private void validateReadPermission(Long userId, EmergencyRequest request) {
        if (SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            return;
        }

        Optional<Patient> patientOpt = patientRepository.findByUserId(userId);
        if (patientOpt.isPresent() && patientOpt.get().getPatientId().equals(request.getPatientId())) {
            return;
        }

        Optional<Driver> driverOpt = driverRepository.findByUserId(userId);
        if (driverOpt.isPresent()) {
            Optional<Trip> tripOpt = tripRepository.findByRequestId(request.getRequestId());
            if (tripOpt.isPresent() && driverOpt.get().getDriverId().equals(tripOpt.get().getDriverId())) {
                return;
            }
        }

        throw new AccessDeniedException("You are not authorized to view this emergency location");
    }

    private EmergencyLocationResponse toResponse(EmergencyCurrentLocation loc) {
        return EmergencyLocationResponse.builder()
                .requestId(loc.getRequestId())
                .latitude(loc.getLatitude())
                .longitude(loc.getLongitude())
                .updatedAt(loc.getUpdatedAt())
                .build();
    }
}
