package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.OrganizationRegistrationFleetCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrganizationRegistrationFleetCountRepository extends JpaRepository<OrganizationRegistrationFleetCount, Long> {
    List<OrganizationRegistrationFleetCount> findByRegistrationRequestId(String registrationRequestId);
}
