package com.lifeline.lifeline_service.hospital.mapper;

import com.lifeline.lifeline_service.hospital.dto.*;
import com.lifeline.lifeline_service.hospital.entity.HospitalBed;
import com.lifeline.lifeline_service.hospital.entity.HospitalBedAvailability;
import com.lifeline.lifeline_service.hospital.entity.HospitalDepartment;
import com.lifeline.lifeline_service.hospital.entity.HospitalOperatingHours;

import org.springframework.stereotype.Component;

@Component
public class HospitalMapper {

    // ============================================================
    // DEPARTMENTS
    // ============================================================

    public HospitalDepartment toEntity(
            HospitalDepartmentRequest request,
            String organizationId
    ) {
        return HospitalDepartment.builder()
                .organizationId(organizationId)
                .departmentName(request.getDepartmentName())
                .description(request.getDescription())
                .build();
    }


    public void updateEntity(
            HospitalDepartment department,
            HospitalDepartmentRequest request
    ) {
        department.setDepartmentName(
                request.getDepartmentName()
        );

        department.setDescription(
                request.getDescription()
        );
    }


    public HospitalDepartmentResponse toResponse(
            HospitalDepartment department
    ) {
        return HospitalDepartmentResponse.builder()
                .departmentId(department.getDepartmentId())
                .organizationId(department.getOrganizationId())
                .departmentName(department.getDepartmentName())
                .description(department.getDescription())
                .createdAt(department.getCreatedAt())
                .updatedAt(department.getUpdatedAt())
                .build();
    }


    // ============================================================
    // HOSPITAL BEDS
    // ============================================================

    public HospitalBed toEntity(
            HospitalBedRequest request,
            String organizationId
    ) {
        return HospitalBed.builder()
                .organizationId(organizationId)
                .wardType(request.getWardType())
                .wardName(request.getWardName())
                .generalBeds(request.getGeneralBeds())
                .privateBeds(request.getPrivateBeds())
                .deluxeBeds(request.getDeluxeBeds())
                .semiPrivateBeds(request.getSemiPrivateBeds())
                .vipBeds(request.getVipBeds())
                .build();
    }


    public void updateEntity(
            HospitalBed bed,
            HospitalBedRequest request
    ) {

        // organizationId is intentionally not changed.
        // wardType is also intentionally not changed.

        bed.setWardName(
                request.getWardName()
        );

        bed.setGeneralBeds(
                request.getGeneralBeds()
        );

        bed.setPrivateBeds(
                request.getPrivateBeds()
        );

        bed.setDeluxeBeds(
                request.getDeluxeBeds()
        );

        bed.setSemiPrivateBeds(
                request.getSemiPrivateBeds()
        );

        bed.setVipBeds(
                request.getVipBeds()
        );
    }


    public HospitalBedResponse toResponse(
            HospitalBed bed
    ) {
        return HospitalBedResponse.builder()
                .hospitalBedId(bed.getHospitalBedId())
                .organizationId(bed.getOrganizationId())
                .wardType(bed.getWardType())
                .wardName(bed.getWardName())
                .generalBeds(bed.getGeneralBeds())
                .privateBeds(bed.getPrivateBeds())
                .deluxeBeds(bed.getDeluxeBeds())
                .semiPrivateBeds(bed.getSemiPrivateBeds())
                .vipBeds(bed.getVipBeds())
                .totalBeds(bed.totalBeds())
                .createdAt(bed.getCreatedAt())
                .updatedAt(bed.getUpdatedAt())
                .build();
    }


    // ============================================================
    // BED AVAILABILITY
    // READ-ONLY
    // ============================================================

    public HospitalBedAvailabilityResponse toResponse(
            HospitalBedAvailability availability
    ) {
        return HospitalBedAvailabilityResponse.builder()
                .organizationId(
                        availability.getOrganizationId()
                )
                .wardType(
                        availability.getWardType()
                )
                .totalBeds(
                        availability.getTotalBeds()
                )
                .occupiedCount(
                        availability.getOccupiedCount()
                )
                .reservedCount(
                        availability.getReservedCount()
                )
                .lockedCount(
                        availability.getLockedCount()
                )
                .availableCount(
                        availability.getAvailableCount()
                )
                .updatedAt(
                        availability.getUpdatedAt()
                )
                .build();
    }


    // ============================================================
    // HOSPITAL OPERATING HOURS
    // ============================================================

    public HospitalOperatingHours toEntity(
            HospitalOperatingHoursRequest request,
            String organizationId
    ) {
        return HospitalOperatingHours.builder()
                .organizationId(organizationId)
                .departmentType(request.getDepartmentType())
                .is24Hours(request.getIs24Hours())
                .fromTime(request.getFromTime())
                .toTime(request.getToTime())
                .monday(request.getMonday())
                .tuesday(request.getTuesday())
                .wednesday(request.getWednesday())
                .thursday(request.getThursday())
                .friday(request.getFriday())
                .saturday(request.getSaturday())
                .sunday(request.getSunday())
                .build();
    }


    public void updateEntity(
            HospitalOperatingHours entity,
            HospitalOperatingHoursRequest request
    ) {

        // organizationId is intentionally not changed.

        entity.setDepartmentType(
                request.getDepartmentType()
        );

        entity.setIs24Hours(
                request.getIs24Hours()
        );

        entity.setFromTime(
                request.getFromTime()
        );

        entity.setToTime(
                request.getToTime()
        );

        entity.setMonday(
                request.getMonday()
        );

        entity.setTuesday(
                request.getTuesday()
        );

        entity.setWednesday(
                request.getWednesday()
        );

        entity.setThursday(
                request.getThursday()
        );

        entity.setFriday(
                request.getFriday()
        );

        entity.setSaturday(
                request.getSaturday()
        );

        entity.setSunday(
                request.getSunday()
        );
    }


    public HospitalOperatingHoursResponse toResponse(
            HospitalOperatingHours entity
    ) {
        return HospitalOperatingHoursResponse.builder()
                .operatingHoursId(
                        entity.getOperatingHoursId()
                )
                .organizationId(
                        entity.getOrganizationId()
                )
                .departmentType(
                        entity.getDepartmentType()
                )
                .is24Hours(
                        entity.getIs24Hours()
                )
                .fromTime(
                        entity.getFromTime()
                )
                .toTime(
                        entity.getToTime()
                )
                .monday(
                        entity.getMonday()
                )
                .tuesday(
                        entity.getTuesday()
                )
                .wednesday(
                        entity.getWednesday()
                )
                .thursday(
                        entity.getThursday()
                )
                .friday(
                        entity.getFriday()
                )
                .saturday(
                        entity.getSaturday()
                )
                .sunday(
                        entity.getSunday()
                )
                .createdAt(
                        entity.getCreatedAt()
                )
                .updatedAt(
                        entity.getUpdatedAt()
                )
                .build();
    }

    // ============================================================
    // HOSPITAL ACCREDITATIONS
    // ============================================================

    public com.lifeline.lifeline_service.hospital.entity.HospitalAccreditation toEntity(
            com.lifeline.lifeline_service.hospital.dto.HospitalAccreditationRequest request,
            String organizationId
    ) {
        return com.lifeline.lifeline_service.hospital.entity.HospitalAccreditation.builder()
                .organizationId(organizationId)
                .accreditationType(request.getAccreditationType())
                .otherName(request.getOtherName())
                .certificateNumber(request.getCertificateNumber())
                .validFrom(request.getValidFrom())
                .validUntil(request.getValidUntil())
                .build();
    }

    public void updateEntity(
            com.lifeline.lifeline_service.hospital.entity.HospitalAccreditation entity,
            com.lifeline.lifeline_service.hospital.dto.HospitalAccreditationRequest request
    ) {
        entity.setAccreditationType(request.getAccreditationType());
        entity.setOtherName(request.getOtherName());
        entity.setCertificateNumber(request.getCertificateNumber());
        entity.setValidFrom(request.getValidFrom());
        entity.setValidUntil(request.getValidUntil());
    }

    public com.lifeline.lifeline_service.hospital.dto.HospitalAccreditationResponse toResponse(
            com.lifeline.lifeline_service.hospital.entity.HospitalAccreditation entity
    ) {
        return com.lifeline.lifeline_service.hospital.dto.HospitalAccreditationResponse.builder()
                .accreditationId(entity.getAccreditationId())
                .organizationId(entity.getOrganizationId())
                .accreditationType(entity.getAccreditationType())
                .otherName(entity.getOtherName())
                .certificateNumber(entity.getCertificateNumber())
                .validFrom(entity.getValidFrom())
                .validUntil(entity.getValidUntil())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}