package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.OrganizationDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrganizationDocumentRepository extends JpaRepository<OrganizationDocument, String> {
    List<OrganizationDocument> findByOrganizationIdAndIsDeletedFalse(String organizationId);
}
