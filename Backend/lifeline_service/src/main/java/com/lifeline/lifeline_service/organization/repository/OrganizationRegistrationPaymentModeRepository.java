package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.OrganizationRegistrationPaymentMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrganizationRegistrationPaymentModeRepository extends JpaRepository<OrganizationRegistrationPaymentMode, Long> {
    List<OrganizationRegistrationPaymentMode> findByRegistrationRequestId(String registrationRequestId);
}
