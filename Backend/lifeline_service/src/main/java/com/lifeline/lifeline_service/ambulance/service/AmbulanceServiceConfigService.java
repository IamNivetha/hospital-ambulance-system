package com.lifeline.lifeline_service.ambulance.service;

import com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceConfigRequest;
import com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceConfigResponse;
import com.lifeline.lifeline_service.ambulance.entity.AmbulanceServiceConfig;
import com.lifeline.lifeline_service.ambulance.mapper.AmbulanceMapper;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceServiceConfigRepository;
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

@Service
@RequiredArgsConstructor
public class AmbulanceServiceConfigService {

    private final OrganizationRepository organizationRepository;
    private final AmbulanceServiceConfigRepository serviceConfigRepository;
    private final AmbulanceMapper mapper;

    // ============================================================
    // CREATE
    // ============================================================

    @Transactional
    public AmbulanceServiceConfigResponse create(
            Long userId,
            AmbulanceServiceConfigRequest request
    ) {
        Organization org = resolveAuthorizedProvider(userId);
        validateConfig(request);

        if (serviceConfigRepository.existsByOrganizationId(org.getOrganizationId())) {
            throw new BadRequestException("Ambulance service config already exists for this organization. Use PUT to update.");
        }

        AmbulanceServiceConfig entity = mapper.toEntity(request, org.getOrganizationId());
        return mapper.toResponse(serviceConfigRepository.save(entity));
    }

    // ============================================================
    // READ
    // ============================================================

    @Transactional(readOnly = true)
    public AmbulanceServiceConfigResponse get(Long userId) {
        Organization org = resolveAuthorizedProvider(userId);

        AmbulanceServiceConfig entity = serviceConfigRepository.findByOrganizationId(org.getOrganizationId())
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance service config not found for organization: " + org.getOrganizationId()));

        return mapper.toResponse(entity);
    }

    // ============================================================
    // UPDATE
    // ============================================================

    @Transactional
    public AmbulanceServiceConfigResponse update(
            Long userId,
            AmbulanceServiceConfigRequest request
    ) {
        Organization org = resolveAuthorizedProvider(userId);
        validateConfig(request);

        AmbulanceServiceConfig entity = serviceConfigRepository.findByOrganizationId(org.getOrganizationId())
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance service config not found for organization: " + org.getOrganizationId()));

        mapper.updateEntity(entity, request);
        return mapper.toResponse(serviceConfigRepository.save(entity));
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

    private void validateConfig(AmbulanceServiceConfigRequest request) {
        if (Boolean.TRUE.equals(request.getService24x7())) {
            if (request.getOperatingFrom() != null || request.getOperatingTo() != null) {
                throw new BadRequestException("operatingFrom and operatingTo must be null when service24x7 is true");
            }
        }

        if (Boolean.FALSE.equals(request.getService24x7()) && request.getOperatingFrom() != null && request.getOperatingTo() != null) {
            if (!request.getOperatingTo().isAfter(request.getOperatingFrom())) {
                throw new BadRequestException("operatingTo must be after operatingFrom");
            }
        }
    }
}
