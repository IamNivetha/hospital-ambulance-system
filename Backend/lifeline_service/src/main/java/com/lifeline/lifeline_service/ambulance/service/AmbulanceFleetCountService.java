package com.lifeline.lifeline_service.ambulance.service;

import com.lifeline.lifeline_service.ambulance.dto.AmbulanceFleetCountRequest;
import com.lifeline.lifeline_service.ambulance.dto.AmbulanceFleetCountResponse;
import com.lifeline.lifeline_service.ambulance.entity.AmbulanceFleetCount;
import com.lifeline.lifeline_service.ambulance.enums.FleetAmbulanceType;
import com.lifeline.lifeline_service.ambulance.mapper.AmbulanceMapper;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceFleetCountRepository;
import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AmbulanceFleetCountService {

    private final OrganizationRepository organizationRepository;
    private final AmbulanceFleetCountRepository fleetCountRepository;
    private final AmbulanceMapper mapper;

    // ============================================================
    // CREATE
    // ============================================================

    @Transactional
    public AmbulanceFleetCountResponse create(
            Long userId,
            AmbulanceFleetCountRequest request
    ) {
        Organization org = resolveAuthorizedProvider(userId);
        validateRequest(request);

        if (fleetCountRepository.existsByOrganizationIdAndAmbulanceType(org.getOrganizationId(), request.getAmbulanceType())) {
            throw new BadRequestException("Fleet count for type " + request.getAmbulanceType() + " is already configured for this organization");
        }

        AmbulanceFleetCount entity = mapper.toEntity(request, org.getOrganizationId());
        return mapper.toResponse(fleetCountRepository.save(entity));
    }

    // ============================================================
    // READ
    // ============================================================

    @Transactional(readOnly = true)
    public List<AmbulanceFleetCountResponse> list(Long userId) {
        Organization org = resolveAuthorizedProvider(userId);

        return fleetCountRepository.findByOrganizationId(org.getOrganizationId())
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    // ============================================================
    // UPDATE
    // ============================================================

    @Transactional
    public AmbulanceFleetCountResponse update(
            Long userId,
            Long fleetCountId,
            AmbulanceFleetCountRequest request
    ) {
        Organization org = resolveAuthorizedProvider(userId);
        validateRequest(request);

        AmbulanceFleetCount entity = fleetCountRepository
                .findByOrganizationIdAndFleetCountId(org.getOrganizationId(), fleetCountId)
                .orElseThrow(() -> new ResourceNotFoundException("Fleet count entry not found: " + fleetCountId));

        if (entity.getAmbulanceType() != request.getAmbulanceType() &&
                fleetCountRepository.existsByOrganizationIdAndAmbulanceType(org.getOrganizationId(), request.getAmbulanceType())) {
            throw new BadRequestException("Fleet count for type " + request.getAmbulanceType() + " is already configured for this organization");
        }

        mapper.updateEntity(entity, request);
        return mapper.toResponse(fleetCountRepository.save(entity));
    }

    // ============================================================
    // DELETE
    // ============================================================

    @Transactional
    public void delete(Long userId, Long fleetCountId) {
        Organization org = resolveAuthorizedProvider(userId);

        AmbulanceFleetCount entity = fleetCountRepository
                .findByOrganizationIdAndFleetCountId(org.getOrganizationId(), fleetCountId)
                .orElseThrow(() -> new ResourceNotFoundException("Fleet count entry not found: " + fleetCountId));

        fleetCountRepository.delete(entity);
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

    private void validateRequest(AmbulanceFleetCountRequest request) {
        if (request.getAmbulanceType() == FleetAmbulanceType.OTHER) {
            if (request.getAmbulanceTypeOther() == null || request.getAmbulanceTypeOther().trim().isEmpty()) {
                throw new BadRequestException("ambulanceTypeOther is required when ambulanceType is OTHER");
            }
        } else {
            request.setAmbulanceTypeOther(null);
        }
    }
}
