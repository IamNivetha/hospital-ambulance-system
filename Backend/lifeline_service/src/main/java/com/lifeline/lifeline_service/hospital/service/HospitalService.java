package com.lifeline.lifeline_service.hospital.service;

import com.lifeline.lifeline_service.common.exception.DuplicateResourceException;
import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.hospital.dto.*;
import com.lifeline.lifeline_service.hospital.entity.HospitalBed;
import com.lifeline.lifeline_service.hospital.entity.HospitalBedAvailability;
import com.lifeline.lifeline_service.hospital.entity.HospitalDepartment;
import com.lifeline.lifeline_service.hospital.enums.WardType;
import com.lifeline.lifeline_service.hospital.mapper.HospitalMapper;
import com.lifeline.lifeline_service.hospital.repository.HospitalBedAvailabilityRepository;
import com.lifeline.lifeline_service.hospital.repository.HospitalBedRepository;
import com.lifeline.lifeline_service.hospital.repository.HospitalDepartmentRepository;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Departments, beds, and (read-only) bed availability all live under a hospital-type
 * organization, so every write here first resolves "my organization" from the caller's
 * userId and confirms org_type = hospital - an ambulance_provider org can never create
 * a ward, matching how those tables are used in practice even though the DB schema
 * itself doesn't enforce org_type at the hospital_beds/hospital_departments level.
 */
@Service
@RequiredArgsConstructor
public class HospitalService {

    private final OrganizationRepository organizationRepository;
    private final HospitalDepartmentRepository departmentRepository;
    private final HospitalBedRepository bedRepository;
    private final HospitalBedAvailabilityRepository bedAvailabilityRepository;
    private final HospitalMapper mapper;

    // ------------------------------------------------------------------
    // Departments
    // ------------------------------------------------------------------

    @Transactional
    public HospitalDepartmentResponse createDepartment(Long userId, HospitalDepartmentRequest request) {
        Organization org = findMyHospital(userId);

        if (departmentRepository.existsByOrganizationIdAndDepartmentNameIgnoreCase(
                org.getOrganizationId(), request.getDepartmentName())) {
            throw new DuplicateResourceException("A department with this name already exists");
        }

        HospitalDepartment department = mapper.toEntity(request, org.getOrganizationId());
        return mapper.toResponse(departmentRepository.save(department));
    }

    @Transactional(readOnly = true)
    public List<HospitalDepartmentResponse> listDepartments(String organizationId) {
        return departmentRepository.findByOrganizationId(organizationId)
                .stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public HospitalDepartmentResponse updateDepartment(Long userId, String departmentId, HospitalDepartmentRequest request) {
        Organization org = findMyHospital(userId);
        HospitalDepartment department = departmentRepository
                .findByOrganizationIdAndDepartmentId(org.getOrganizationId(), departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + departmentId));

        mapper.updateEntity(department, request);
        return mapper.toResponse(departmentRepository.save(department));
    }

    @Transactional
    public void deleteDepartment(Long userId, String departmentId) {
        Organization org = findMyHospital(userId);
        HospitalDepartment department = departmentRepository
                .findByOrganizationIdAndDepartmentId(org.getOrganizationId(), departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + departmentId));

        departmentRepository.delete(department);
    }

    // ------------------------------------------------------------------
    // Beds (capacity) - hospital_bed_availability rows are created/synced automatically by DB triggers
    // ------------------------------------------------------------------

    @Transactional
    public HospitalBedResponse createOrUpdateWard(Long userId, HospitalBedRequest request) {
        Organization org = findMyHospital(userId);

        HospitalBed bed = bedRepository.findByOrganizationIdAndWardType(org.getOrganizationId(), request.getWardType())
                .map(existing -> {
                    mapper.updateEntity(existing, request);
                    return existing;
                })
                .orElseGet(() -> mapper.toEntity(request, org.getOrganizationId()));

        return mapper.toResponse(bedRepository.save(bed));
    }

    @Transactional(readOnly = true)
    public List<HospitalBedResponse> listBeds(String organizationId) {
        return bedRepository.findByOrganizationId(organizationId)
                .stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public void deleteWard(Long userId, WardType wardType) {
        Organization org = findMyHospital(userId);
        HospitalBed bed = bedRepository.findByOrganizationIdAndWardType(org.getOrganizationId(), wardType)
                .orElseThrow(() -> new ResourceNotFoundException("No ward of type " + wardType + " found"));

        // NOTE: trg_hospitalbeds_ad in the DB will reject this delete (SIGNAL 45000) if the ward
        // still has occupied/reserved/locked beds - that error surfaces as a generic 500 today.
        // Add a dedicated DataIntegrityViolationException handler if you want a cleaner 409 for it.
        bedRepository.delete(bed);
    }

    // ------------------------------------------------------------------
    // Bed availability - read-only, see HospitalBedAvailability's javadoc
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<HospitalBedAvailabilityResponse> listAvailability(String organizationId) {
        return bedAvailabilityRepository.findByOrganizationId(organizationId)
                .stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public HospitalBedAvailabilityResponse getAvailability(String organizationId, WardType wardType) {
        HospitalBedAvailability availability = bedAvailabilityRepository
                .findByOrganizationIdAndWardType(organizationId, wardType)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No bed availability record for ward type " + wardType));
        return mapper.toResponse(availability);
    }

    // ------------------------------------------------------------------
    // Internal helpers
    // ------------------------------------------------------------------

    private Organization findMyHospital(Long userId) {
        Organization org = organizationRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No organization registered for current user"));

        if (org.getOrgType() != OrgType.hospital) {
            throw new IllegalArgumentException("Only hospital-type organizations can manage departments/beds");
        }
        return org;
    }
}
