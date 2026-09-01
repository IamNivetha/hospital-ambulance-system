package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.OrganizationRegistrationServiceArea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrganizationRegistrationServiceAreaRepository extends JpaRepository<OrganizationRegistrationServiceArea, Long> {
    Optional<OrganizationRegistrationServiceArea> findByRegistrationRequestId(String registrationRequestId);
}
