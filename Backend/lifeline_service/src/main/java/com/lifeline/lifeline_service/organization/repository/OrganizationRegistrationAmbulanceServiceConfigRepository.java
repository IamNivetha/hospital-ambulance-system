package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.OrganizationRegistrationAmbulanceServiceConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrganizationRegistrationAmbulanceServiceConfigRepository extends JpaRepository<OrganizationRegistrationAmbulanceServiceConfig, Long> {
    Optional<OrganizationRegistrationAmbulanceServiceConfig> findByRegistrationRequestId(String registrationRequestId);
    boolean existsByRegistrationRequestId(String registrationRequestId);
}
