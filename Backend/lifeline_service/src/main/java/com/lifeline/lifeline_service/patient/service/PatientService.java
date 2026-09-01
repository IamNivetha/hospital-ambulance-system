package com.lifeline.lifeline_service.patient.service;

import com.lifeline.lifeline_service.common.exception.DuplicateResourceException;
import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.patient.dto.PatientRequest;
import com.lifeline.lifeline_service.patient.dto.PatientResponse;
import com.lifeline.lifeline_service.patient.entity.Patient;
import com.lifeline.lifeline_service.patient.mapper.PatientMapper;
import com.lifeline.lifeline_service.patient.repository.PatientRepository;
import com.lifeline.lifeline_service.trip.repository.TripRepository;
import com.lifeline.lifeline_service.driver.repository.DriverRepository;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import com.lifeline.lifeline_service.trip.entity.Trip;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;
    private final TripRepository tripRepository;
    private final DriverRepository driverRepository;
    private final OrganizationRepository organizationRepository;

    @Transactional
    public PatientResponse createProfile(Long userId, PatientRequest request) {
        if (patientRepository.existsByUserId(userId)) {
            throw new DuplicateResourceException("Patient profile already exists for this user");
        }
        if (patientRepository.existsByPhone(request.getPhone())) {
            throw new DuplicateResourceException("Phone number already in use");
        }

        Patient patient = patientMapper.toEntity(request, userId);
        Patient saved = patientRepository.save(patient);
        return patientMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PatientResponse getByUserId(Long userId) {
        return patientMapper.toResponse(findByUserId(userId));
    }

    @Transactional(readOnly = true)
    public PatientResponse getById(Long patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + patientId));

        Long currentUserId = SecurityUtils.currentUserId();

        // 1. Check if SYSTEM_ADMIN
        if (SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            return patientMapper.toResponse(patient);
        }

        // 2. Check if the patient themselves
        if (patient.getUserId().equals(currentUserId)) {
            return patientMapper.toResponse(patient);
        }

        // 3. Check if active/assigned driver or hospital on a trip involving this patient
        List<Trip> activeTrips = tripRepository.findByPatientIdOrderByCreatedAtDesc(patientId);

        // Check driver
        var driverOpt = driverRepository.findByUserId(currentUserId);
        if (driverOpt.isPresent()) {
            String driverId = driverOpt.get().getDriverId();
            boolean isAssignedDriver = activeTrips.stream()
                    .anyMatch(t -> driverId.equals(t.getDriverId()));
            if (isAssignedDriver) {
                return patientMapper.toResponse(patient);
            }
        }

        // Check hospital / provider org
        var orgOpt = organizationRepository.findByUserId(currentUserId);
        if (orgOpt.isPresent()) {
            String orgId = orgOpt.get().getOrganizationId();
            boolean isAssignedHospital = activeTrips.stream()
                    .anyMatch(t -> orgId.equals(t.getHospitalOrganizationId()));
            if (isAssignedHospital) {
                return patientMapper.toResponse(patient);
            }
        }

        throw new AccessDeniedException("Access denied: You do not have permission to view this patient profile.");
    }

    @Transactional
    public PatientResponse updateProfile(Long userId, PatientRequest request) {
        Patient patient = findByUserId(userId);

        if (!patient.getPhone().equals(request.getPhone())
                && patientRepository.existsByPhone(request.getPhone())) {
            throw new DuplicateResourceException("Phone number already in use");
        }

        patientMapper.updateEntity(patient, request);
        return patientMapper.toResponse(patientRepository.save(patient));
    }

    @Transactional
    public void deleteProfile(Long userId) {
        patientRepository.delete(findByUserId(userId));
    }

    protected Patient findByUserId(Long userId) {
        return patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found for current user"));
    }
}
