package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.OrganizationRegistrationReviewHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrganizationRegistrationReviewHistoryRepository extends JpaRepository<OrganizationRegistrationReviewHistory, String> {
    List<OrganizationRegistrationReviewHistory> findByRegistrationRequestIdOrderByReviewedAtDesc(String registrationRequestId);
}
