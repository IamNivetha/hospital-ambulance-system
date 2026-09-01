package com.lifeline.lifeline_service.hospital.repository;

import com.lifeline.lifeline_service.hospital.entity.HospitalOperatingHours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HospitalOperatingHoursRepository
        extends JpaRepository<HospitalOperatingHours, String> {

    List<HospitalOperatingHours> findByOrganizationId(
            String organizationId
    );

    Optional<HospitalOperatingHours>
    findByOrganizationIdAndOperatingHoursId(
            String organizationId,
            String operatingHoursId
    );
}