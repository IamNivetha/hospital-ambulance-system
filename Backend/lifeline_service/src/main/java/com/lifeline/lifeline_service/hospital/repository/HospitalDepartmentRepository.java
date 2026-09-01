package com.lifeline.lifeline_service.hospital.repository;

import com.lifeline.lifeline_service.hospital.entity.HospitalDepartment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HospitalDepartmentRepository
        extends JpaRepository<HospitalDepartment, String> {

    boolean existsByOrganizationIdAndDepartmentNameIgnoreCase(
            String organizationId,
            String departmentName
    );

    List<HospitalDepartment> findByOrganizationId(
            String organizationId
    );

    Optional<HospitalDepartment> findByOrganizationIdAndDepartmentId(
            String organizationId,
            String departmentId
    );
}