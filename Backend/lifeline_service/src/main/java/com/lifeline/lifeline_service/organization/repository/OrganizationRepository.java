package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.organization.enums.OrgVerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, String> {
    Optional<Organization> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
    List<Organization> findByOrgType(OrgType orgType);
    List<Organization> findByVerificationStatus(OrgVerificationStatus status);
}
