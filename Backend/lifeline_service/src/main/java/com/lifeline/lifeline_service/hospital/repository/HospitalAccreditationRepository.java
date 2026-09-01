package com.lifeline.lifeline_service.hospital.repository;

import com.lifeline.lifeline_service.hospital.entity.HospitalAccreditation;
import com.lifeline.lifeline_service.hospital.enums.AccreditationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HospitalAccreditationRepository extends JpaRepository<HospitalAccreditation, Long> {

    List<HospitalAccreditation> findByOrganizationId(String organizationId);

    Optional<HospitalAccreditation> findByOrganizationIdAndAccreditationId(
            String organizationId,
            Long accreditationId
    );

    boolean existsByOrganizationIdAndAccreditationType(
            String organizationId,
            AccreditationType accreditationType
    );
}
