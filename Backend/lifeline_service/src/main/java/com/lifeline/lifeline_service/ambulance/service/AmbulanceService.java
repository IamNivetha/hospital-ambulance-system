package com.lifeline.lifeline_service.ambulance.service;

import com.lifeline.lifeline_service.ambulance.dto.*;
import com.lifeline.lifeline_service.ambulance.entity.*;
import com.lifeline.lifeline_service.ambulance.enums.AmbulanceStatus;
import com.lifeline.lifeline_service.ambulance.enums.AmbulanceType;
import com.lifeline.lifeline_service.ambulance.mapper.AmbulanceMapper;
import com.lifeline.lifeline_service.ambulance.repository.*;
import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.organization.enums.OrgVerificationStatus;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AmbulanceService {

    private final OrganizationRepository organizationRepository;
    private final AmbulanceRepository ambulanceRepository;
    private final AmbulanceDocumentRepository documentRepository;
    private final AmbulanceStatusHistoryRepository statusHistoryRepository;
    private final AmbulanceMapper mapper;

    // ============================================================
    // CREATE
    // ============================================================

    @Transactional
    public AmbulanceResponse create(
            Long userId,
            AmbulanceRequest request
    ) {
        Organization org = resolveAuthorizedProvider(userId);
        validateRequest(request);

        // Verify registration number uniqueness
        if (ambulanceRepository.existsByRegistrationNumber(request.getRegistrationNumber())) {
            throw new BadRequestException("Registration number is already in use");
        }

        Ambulance entity = mapper.toEntity(request, org.getOrganizationId());
        return mapper.toResponse(ambulanceRepository.save(entity));
    }

    // ============================================================
    // READ (SINGLE)
    // ============================================================

    @Transactional(readOnly = true)
    public AmbulanceResponse get(Long userId, String ambulanceId) {
        Organization org = resolveAuthorizedProvider(userId);

        Ambulance entity = ambulanceRepository
                .findByOrganizationIdAndAmbulanceId(org.getOrganizationId(), ambulanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + ambulanceId));

        return mapper.toResponse(entity);
    }

    // ============================================================
    // LIST (WITH OPTIONAL FILTERING)
    // ============================================================

    @Transactional(readOnly = true)
    public List<AmbulanceResponse> list(
            Long userId,
            AmbulanceStatus status,
            AmbulanceType ambulanceType
    ) {
        Organization org = resolveAuthorizedProvider(userId);

        List<Ambulance> list;
        if (status != null && ambulanceType != null) {
            list = ambulanceRepository.findByOrganizationIdAndStatusAndAmbulanceType(
                    org.getOrganizationId(), status, ambulanceType);
        } else if (status != null) {
            list = ambulanceRepository.findByOrganizationIdAndStatus(org.getOrganizationId(), status);
        } else if (ambulanceType != null) {
            list = ambulanceRepository.findByOrganizationIdAndAmbulanceType(org.getOrganizationId(), ambulanceType);
        } else {
            list = ambulanceRepository.findByOrganizationId(org.getOrganizationId());
        }

        return list.stream()
                .map(mapper::toResponse)
                .toList();
    }

    // ============================================================
    // UPDATE
    // ============================================================

    @Transactional
    public AmbulanceResponse update(
            Long userId,
            String ambulanceId,
            AmbulanceRequest request
    ) {
        Organization org = resolveAuthorizedProvider(userId);
        validateRequest(request);

        Ambulance entity = ambulanceRepository
                .findByOrganizationIdAndAmbulanceId(org.getOrganizationId(), ambulanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + ambulanceId));

        // Verify registration number uniqueness (except current ambulance)
        if (ambulanceRepository.existsByRegistrationNumberAndAmbulanceIdNot(
                request.getRegistrationNumber(), ambulanceId)) {
            throw new BadRequestException("Registration number is already in use by another ambulance");
        }

        mapper.updateEntity(entity, request);
        return mapper.toResponse(ambulanceRepository.save(entity));
    }

    // ============================================================
    // DELETE
    // ============================================================

    @Transactional
    public void delete(Long userId, String ambulanceId) {
        Organization org = resolveAuthorizedProvider(userId);

        Ambulance entity = ambulanceRepository
                .findByOrganizationIdAndAmbulanceId(org.getOrganizationId(), ambulanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + ambulanceId));

        if (entity.getStatus() == AmbulanceStatus.active || entity.getStatus() == AmbulanceStatus.assigned) {
            throw new BadRequestException("Cannot delete an ambulance that is currently active or assigned to a trip");
        }

        ambulanceRepository.delete(entity);
    }

    // ============================================================
    // AUTHORIZATION & HELPERS
    // ============================================================

    private Organization resolveAuthorizedProvider(Long userId) {
        Organization org = organizationRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No organization registered for current user"));

        if (org.getOrgType() == OrgType.hospital) {
            if (!Boolean.TRUE.equals(org.getHasAmbulanceService())) {
                throw new IllegalArgumentException("This hospital does not provide ambulance services");
            }
        } else if (org.getOrgType() != OrgType.ambulance_provider) {
            throw new IllegalArgumentException("Only ambulance providers or hospitals with ambulance services can own ambulances");
        }

        return org;
    }

    private void validateRequest(AmbulanceRequest request) {
        if (request.getAmbulanceType() == AmbulanceType.OTHER) {
            if (request.getAmbulanceTypeOther() == null || request.getAmbulanceTypeOther().trim().isEmpty()) {
                throw new BadRequestException("ambulanceTypeOther is required when ambulanceType is OTHER");
            }
        } else {
            request.setAmbulanceTypeOther(null);
        }
    }

    // ============================================================
    // STATUS HISTORY LOGGING
    // ============================================================

    @Transactional
    public AmbulanceResponse updateStatus(
            Long userId,
            String ambulanceId,
            AmbulanceStatusUpdateRequest request
    ) {
        if (request == null || request.getStatus() == null) {
            throw new BadRequestException("Ambulance status is required");
        }

        String orgId = resolveAuthorizedOrgIdForStatusUpdate(userId);

        Ambulance ambulance = ambulanceRepository.findById(ambulanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + ambulanceId));

        if (!ambulance.getOrganizationId().equals(orgId)) {
            throw new AccessDeniedException("You do not have permission to update status for this ambulance");
        }

        AmbulanceStatus oldStatus = ambulance.getStatus();
        AmbulanceStatus newStatus = request.getStatus();

        // If status doesn't change, we skip log creation
        if (oldStatus != newStatus) {
            AmbulanceStatusHistory history = AmbulanceStatusHistory.builder()
                    .ambulanceId(ambulanceId)
                    .oldStatus(oldStatus.name())
                    .newStatus(newStatus.name())
                    .changedBy(userId)
                    .remarks(request.getRemarks())
                    .build();

            statusHistoryRepository.save(history);

            ambulance.setStatus(newStatus);
            ambulance = ambulanceRepository.save(ambulance);
        }

        return mapper.toResponse(ambulance);
    }

    @Transactional(readOnly = true)
    public List<AmbulanceStatusHistoryResponse> getStatusHistory(
            Long userId,
            String ambulanceId
    ) {
        String orgId = resolveAuthorizedOrgIdForStatusUpdate(userId);

        Ambulance ambulance = ambulanceRepository.findById(ambulanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + ambulanceId));

        if (!ambulance.getOrganizationId().equals(orgId)) {
            throw new AccessDeniedException("You do not have permission to view status history for this ambulance");
        }

        List<AmbulanceStatusHistory> history = statusHistoryRepository.findByAmbulanceIdOrderByChangedAtDesc(ambulanceId);
        return history.stream()
                .map(mapper::toResponse)
                .toList();
    }

    private String resolveAuthorizedOrgIdForStatusUpdate(Long userId) {
        // 1. Check if user has an organization profile
        Optional<Organization> orgOpt = organizationRepository.findByUserId(userId);
        if (orgOpt.isPresent()) {
            Organization org = orgOpt.get();
            if (org.getOrgType() == OrgType.hospital) {
                if (!Boolean.TRUE.equals(org.getHasAmbulanceService())) {
                    throw new IllegalArgumentException("This hospital does not provide ambulance services");
                }
            } else if (org.getOrgType() != OrgType.ambulance_provider) {
                throw new IllegalArgumentException("Only ambulance providers or hospitals with ambulance services can own ambulances");
            }
            return org.getOrganizationId();
        }

        // 2. Otherwise check if user is a driver
        Optional<String> driverIdOpt = documentRepository.findDriverIdByUserId(userId);
        if (driverIdOpt.isPresent()) {
            return documentRepository.findDriverOrgId(driverIdOpt.get())
                    .orElseThrow(() -> new ResourceNotFoundException("Driver does not belong to any organization"));
        }

        throw new AccessDeniedException("Only ambulance providers, hospitals with ambulance service, or registered drivers can manage ambulances");
    }
}
