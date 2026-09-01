package com.lifeline.lifeline_service.ambulance.service;

import com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceAreaRequest;
import com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceAreaResponse;
import com.lifeline.lifeline_service.ambulance.entity.AmbulanceServiceArea;
import com.lifeline.lifeline_service.ambulance.enums.CoverageType;
import com.lifeline.lifeline_service.ambulance.mapper.AmbulanceMapper;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceServiceAreaRepository;
import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AmbulanceServiceAreaService {

    private final AmbulanceServiceAreaRepository serviceAreaRepository;
    private final OrganizationRepository organizationRepository;
    private final AmbulanceMapper mapper;

    @Transactional
    public AmbulanceServiceAreaResponse create(
            Long userId,
            AmbulanceServiceAreaRequest request
    ) {
        Organization org = resolveAuthorizedProvider(userId);

        if (serviceAreaRepository.existsByOrganizationId(org.getOrganizationId())) {
            throw new BadRequestException("Service area configuration already exists for this organization");
        }

        validateRequest(request);

        AmbulanceServiceArea entity = mapper.toEntity(request, org.getOrganizationId());
        return mapper.toResponse(serviceAreaRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public AmbulanceServiceAreaResponse get(Long userId) {
        Organization org = resolveAuthorizedProvider(userId);

        AmbulanceServiceArea entity = serviceAreaRepository.findByOrganizationId(org.getOrganizationId())
                .orElseThrow(() -> new ResourceNotFoundException("No service area configuration registered for current organization"));

        return mapper.toResponse(entity);
    }

    @Transactional
    public AmbulanceServiceAreaResponse update(
            Long userId,
            AmbulanceServiceAreaRequest request
    ) {
        Organization org = resolveAuthorizedProvider(userId);

        AmbulanceServiceArea entity = serviceAreaRepository.findByOrganizationId(org.getOrganizationId())
                .orElseThrow(() -> new ResourceNotFoundException("No service area configuration registered for current organization"));

        validateRequest(request);

        mapper.updateEntity(entity, request);
        return mapper.toResponse(serviceAreaRepository.save(entity));
    }

    @Transactional
    public void delete(Long userId) {
        Organization org = resolveAuthorizedProvider(userId);

        AmbulanceServiceArea entity = serviceAreaRepository.findByOrganizationId(org.getOrganizationId())
                .orElseThrow(() -> new ResourceNotFoundException("No service area configuration registered for current organization"));

        serviceAreaRepository.delete(entity);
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
            throw new IllegalArgumentException("Only ambulance providers or hospitals with ambulance services can configure service areas");
        }

        return org;
    }

    private void validateRequest(AmbulanceServiceAreaRequest request) {
        if (request.getCoverageType() == CoverageType.SPECIFIC_AREAS) {
            if (request.getSpecificAreas() == null || request.getSpecificAreas().isEmpty()) {
                throw new BadRequestException("specificAreas list is required and cannot be empty when coverageType is SPECIFIC_AREAS");
            }
        } else {
            request.setSpecificAreas(null);
        }
    }
}
