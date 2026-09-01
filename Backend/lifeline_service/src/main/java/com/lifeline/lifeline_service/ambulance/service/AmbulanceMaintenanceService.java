package com.lifeline.lifeline_service.ambulance.service;

import com.lifeline.lifeline_service.ambulance.dto.MaintenanceRequest;
import com.lifeline.lifeline_service.ambulance.dto.MaintenanceResponse;
import com.lifeline.lifeline_service.ambulance.entity.Ambulance;
import com.lifeline.lifeline_service.ambulance.entity.AmbulanceMaintenanceHistory;
import com.lifeline.lifeline_service.ambulance.enums.MaintenanceStatus;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceMaintenanceHistoryRepository;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceRepository;
import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AmbulanceMaintenanceService {

    private final AmbulanceMaintenanceHistoryRepository maintenanceRepository;
    private final AmbulanceRepository ambulanceRepository;
    private final OrganizationRepository organizationRepository;

    @Transactional
    public MaintenanceResponse logMaintenance(Long userId, String ambulanceId, MaintenanceRequest request) {
        Ambulance ambulance = ambulanceRepository.findById(ambulanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + ambulanceId));

        validateOwnership(userId, ambulance);

        AmbulanceMaintenanceHistory history = AmbulanceMaintenanceHistory.builder()
                .ambulanceId(ambulanceId)
                .maintenanceType(request.getMaintenanceType())
                .description(request.getDescription())
                .maintenanceDate(request.getMaintenanceDate())
                .cost(request.getCost())
                .nextMaintenanceDate(request.getNextMaintenanceDate())
                .status(request.getStatus() != null ? request.getStatus() : MaintenanceStatus.COMPLETED)
                .performedBy(request.getPerformedBy())
                .notes(request.getNotes())
                .completedAt(request.getCompletedAt())
                .createdBy(userId)
                .build();

        return toResponse(maintenanceRepository.save(history));
    }

    @Transactional(readOnly = true)
    public List<MaintenanceResponse> listMaintenanceHistory(Long userId, String ambulanceId) {
        Ambulance ambulance = ambulanceRepository.findById(ambulanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + ambulanceId));

        validateOwnership(userId, ambulance);

        return maintenanceRepository.findByAmbulanceIdOrderByMaintenanceDateDesc(ambulanceId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MaintenanceResponse getMaintenanceDetail(Long userId, String ambulanceId, String maintenanceId) {
        Ambulance ambulance = ambulanceRepository.findById(ambulanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + ambulanceId));

        validateOwnership(userId, ambulance);

        AmbulanceMaintenanceHistory history = maintenanceRepository.findById(maintenanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found: " + maintenanceId));

        if (!history.getAmbulanceId().equals(ambulanceId)) {
            throw new IllegalArgumentException("Maintenance record does not belong to the specified ambulance");
        }

        return toResponse(history);
    }

    @Transactional
    public MaintenanceResponse updateMaintenance(Long userId, String ambulanceId, String maintenanceId, MaintenanceRequest request) {
        Ambulance ambulance = ambulanceRepository.findById(ambulanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + ambulanceId));

        validateOwnership(userId, ambulance);

        AmbulanceMaintenanceHistory history = maintenanceRepository.findById(maintenanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found: " + maintenanceId));

        if (!history.getAmbulanceId().equals(ambulanceId)) {
            throw new IllegalArgumentException("Maintenance record does not belong to the specified ambulance");
        }

        history.setMaintenanceType(request.getMaintenanceType());
        history.setDescription(request.getDescription());
        history.setMaintenanceDate(request.getMaintenanceDate());
        history.setCost(request.getCost());
        history.setNextMaintenanceDate(request.getNextMaintenanceDate());
        if (request.getStatus() != null) {
            history.setStatus(request.getStatus());
        }
        history.setPerformedBy(request.getPerformedBy());
        history.setNotes(request.getNotes());
        history.setCompletedAt(request.getCompletedAt());

        return toResponse(maintenanceRepository.save(history));
    }

    private void validateOwnership(Long userId, Ambulance ambulance) {
        if (SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            return;
        }

        Organization org = organizationRepository.findByUserId(userId)
                .orElseThrow(() -> new AccessDeniedException("Only organization administrators or system admins can access this data"));

        if (!ambulance.getOrganizationId().equals(org.getOrganizationId())) {
            throw new AccessDeniedException("You do not have permission to access data for this ambulance");
        }
    }

    private MaintenanceResponse toResponse(AmbulanceMaintenanceHistory h) {
        return MaintenanceResponse.builder()
                .maintenanceId(h.getMaintenanceId())
                .ambulanceId(h.getAmbulanceId())
                .maintenanceType(h.getMaintenanceType())
                .description(h.getDescription())
                .maintenanceDate(h.getMaintenanceDate())
                .cost(h.getCost())
                .nextMaintenanceDate(h.getNextMaintenanceDate())
                .status(h.getStatus())
                .performedBy(h.getPerformedBy())
                .notes(h.getNotes())
                .completedAt(h.getCompletedAt())
                .createdBy(h.getCreatedBy())
                .createdAt(h.getCreatedAt())
                .updatedAt(h.getUpdatedAt())
                .build();
    }
}
