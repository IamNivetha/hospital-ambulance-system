package com.lifeline.lifeline_service.hospital.service;

import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.hospital.dto.HospitalOperatingHoursRequest;
import com.lifeline.lifeline_service.hospital.dto.HospitalOperatingHoursResponse;
import com.lifeline.lifeline_service.hospital.entity.HospitalOperatingHours;
import com.lifeline.lifeline_service.hospital.mapper.HospitalMapper;
import com.lifeline.lifeline_service.hospital.repository.HospitalOperatingHoursRepository;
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
public class HospitalOperatingHoursService {

    private final OrganizationRepository organizationRepository;
    private final HospitalOperatingHoursRepository operatingHoursRepository;
    private final HospitalMapper mapper;

    // ============================================================
    // CREATE
    // ============================================================

    @Transactional
    public HospitalOperatingHoursResponse create(
            Long userId,
            HospitalOperatingHoursRequest request
    ) {
        Organization org = resolveAuthorizedHospital(userId);
        validateTimes(request);

        HospitalOperatingHours entity = mapper.toEntity(request, org.getOrganizationId());
        return mapper.toResponse(operatingHoursRepository.save(entity));
    }

    // ============================================================
    // READ
    // ============================================================

    @Transactional(readOnly = true)
    public List<HospitalOperatingHoursResponse> list(String organizationId) {
        ensureOrganizationExists(organizationId);

        return operatingHoursRepository.findByOrganizationId(organizationId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    // ============================================================
    // UPDATE
    // ============================================================

    @Transactional
    public HospitalOperatingHoursResponse update(
            Long userId,
            String operatingHoursId,
            HospitalOperatingHoursRequest request
    ) {
        Organization org = resolveAuthorizedHospital(userId);
        validateTimes(request);

        HospitalOperatingHours entity = operatingHoursRepository
                .findByOrganizationIdAndOperatingHoursId(org.getOrganizationId(), operatingHoursId)
                .orElseThrow(() -> new ResourceNotFoundException("Operating hours entry not found: " + operatingHoursId));

        mapper.updateEntity(entity, request);
        return mapper.toResponse(operatingHoursRepository.save(entity));
    }

    // ============================================================
    // DELETE
    // ============================================================

    @Transactional
    public void delete(Long userId, String operatingHoursId) {
        Organization org = resolveAuthorizedHospital(userId);

        HospitalOperatingHours entity = operatingHoursRepository
                .findByOrganizationIdAndOperatingHoursId(org.getOrganizationId(), operatingHoursId)
                .orElseThrow(() -> new ResourceNotFoundException("Operating hours entry not found: " + operatingHoursId));

        operatingHoursRepository.delete(entity);
    }

    // ============================================================
    // AUTHORIZATION & HELPERS
    // ============================================================

    private Organization resolveAuthorizedHospital(Long userId) {
        Organization org = organizationRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No organization registered for current user"));

        if (org.getOrgType() != OrgType.hospital) {
            throw new IllegalArgumentException("Only hospital-type organizations can manage operating hours");
        }

        return org;
    }

    private void ensureOrganizationExists(String organizationId) {
        if (!organizationRepository.existsById(organizationId)) {
            throw new ResourceNotFoundException("Organization not found: " + organizationId);
        }
    }

    private void validateTimes(HospitalOperatingHoursRequest request) {
        if (Boolean.TRUE.equals(request.getIs24Hours())) {
            if (request.getFromTime() != null || request.getToTime() != null) {
                throw new BadRequestException("From time and to time must be null when is24Hours is true");
            }
        } else {
            if (request.getFromTime() == null || request.getToTime() == null) {
                throw new BadRequestException("From time and to time are required when is24Hours is false");
            }
            if (!request.getToTime().isAfter(request.getFromTime())) {
                throw new BadRequestException("To time must be after from time");
            }
        }
    }
}