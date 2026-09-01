package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.OrganizationRegistrationDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrganizationRegistrationDocumentRepository extends JpaRepository<OrganizationRegistrationDocument, String> {
    List<OrganizationRegistrationDocument> findByRegistrationRequestIdAndIsDeletedFalse(String registrationRequestId);
}
