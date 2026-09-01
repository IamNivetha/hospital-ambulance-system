package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.OrganizationAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrganizationAuditLogRepository extends JpaRepository<OrganizationAuditLog, String> {
    List<OrganizationAuditLog> findByOrganizationIdOrderByCreatedAtDesc(String organizationId);
}
