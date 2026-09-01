package com.lifeline.lifeline_service.hospital.repository;

import com.lifeline.lifeline_service.hospital.entity.HospitalBed;
import com.lifeline.lifeline_service.hospital.enums.WardType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HospitalBedRepository extends JpaRepository<HospitalBed, String> {
    List<HospitalBed> findByOrganizationId(String organizationId);
    Optional<HospitalBed> findByOrganizationIdAndWardType(String organizationId, WardType wardType);
    boolean existsByOrganizationIdAndWardType(String organizationId, WardType wardType);
}
