package com.lifeline.lifeline_service.hospital.service;

import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.hospital.dto.HospitalAccreditationRequest;
import com.lifeline.lifeline_service.hospital.dto.HospitalAccreditationResponse;
import com.lifeline.lifeline_service.hospital.entity.HospitalAccreditation;
import com.lifeline.lifeline_service.hospital.enums.AccreditationType;
import com.lifeline.lifeline_service.hospital.mapper.HospitalMapper;
import com.lifeline.lifeline_service.hospital.repository.HospitalAccreditationRepository;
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
public class HospitalAccreditationService {

    private final OrganizationRepository organizationRepository;
    private final HospitalAccreditationRepository accreditationRepository;
    private final HospitalMapper mapper;

    // ============================================================
    // CREATE
    // ============================================================

    @Transactional
    public HospitalAccreditationResponse create(
            Long userId,
            HospitalAccreditationRequest request
    ) {
        Organization org = resolveAuthorizedHospital(userId);
        validateRequest(request);

        if (accreditationRepository.existsByOrganizationIdAndAccreditationType(
                org.getOrganizationId(), request.getAccreditationType())) {
            throw new BadRequestException("Accreditation of type " + request.getAccreditationType() + " already exists for this hospital");
        }

        HospitalAccreditation entity = mapper.toEntity(request, org.getOrganizationId());
        return mapper.toResponse(accreditationRepository.save(entity));
    }

    // ============================================================
    // READ
    // ============================================================

    @Transactional(readOnly = true)
    public List<HospitalAccreditationResponse> list(String organizationId) {
        ensureOrganizationExists(organizationId);

        return accreditationRepository.findByOrganizationId(organizationId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    // ============================================================
    // UPDATE
    // ============================================================

    @Transactional
    public HospitalAccreditationResponse update(
            Long userId,
            Long accreditationId,
            HospitalAccreditationRequest request
    ) {
        Organization org = resolveAuthorizedHospital(userId);
        validateRequest(request);

        HospitalAccreditation entity = accreditationRepository
                .findByOrganizationIdAndAccreditationId(org.getOrganizationId(), accreditationId)
                .orElseThrow(() -> new ResourceNotFoundException("Accreditation entry not found: " + accreditationId));

        if (entity.getAccreditationType() != request.getAccreditationType() &&
                accreditationRepository.existsByOrganizationIdAndAccreditationType(
                        org.getOrganizationId(), request.getAccreditationType())) {
            throw new BadRequestException("Accreditation of type " + request.getAccreditationType() + " already exists for this hospital");
        }

        mapper.updateEntity(entity, request);
        return mapper.toResponse(accreditationRepository.save(entity));
    }

    // ============================================================
    // DELETE
    // ============================================================

    @Transactional
    public void delete(Long userId, Long accreditationId) {
        Organization org = resolveAuthorizedHospital(userId);

        HospitalAccreditation entity = accreditationRepository
                .findByOrganizationIdAndAccreditationId(org.getOrganizationId(), accreditationId)
                .orElseThrow(() -> new ResourceNotFoundException("Accreditation entry not found: " + accreditationId));

        accreditationRepository.delete(entity);
    }

    // ============================================================
    // AUTHORIZATION & HELPERS
    // ============================================================

    private Organization resolveAuthorizedHospital(Long userId) {
        Organization org = organizationRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No organization registered for current user"));

        if (org.getOrgType() != OrgType.hospital) {
            throw new IllegalArgumentException("Only hospital-type organizations are allowed");
        }

        return org;
    }

    private void ensureOrganizationExists(String organizationId) {
        if (!organizationRepository.existsById(organizationId)) {
            throw new ResourceNotFoundException("Organization not found: " + organizationId);
        }
    }

    private void validateRequest(HospitalAccreditationRequest request) {
        if (request.getAccreditationType() == AccreditationType.OTHER) {
            if (request.getOtherName() == null || request.getOtherName().trim().isEmpty()) {
                throw new BadRequestException("Other accreditation name is required when type is OTHER");
            }
        } else {
            request.setOtherName(null);
        }
    }
}
