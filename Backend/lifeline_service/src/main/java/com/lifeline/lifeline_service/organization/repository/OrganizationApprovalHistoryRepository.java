package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.OrganizationApprovalHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrganizationApprovalHistoryRepository extends JpaRepository<OrganizationApprovalHistory, String> {
    List<OrganizationApprovalHistory> findByOrganizationIdOrderByActionAtDesc(String organizationId);
}
