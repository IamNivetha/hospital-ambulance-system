package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.OrganizationRegistrationRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrganizationRegistrationRequestRepository extends JpaRepository<OrganizationRegistrationRequest, String> {
    Optional<OrganizationRegistrationRequest> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
}
