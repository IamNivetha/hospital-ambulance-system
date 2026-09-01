package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.NgoDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NgoDetailRepository extends JpaRepository<NgoDetail, Long> {
    Optional<NgoDetail> findByOrganizationId(String organizationId);
    boolean existsByOrganizationId(String organizationId);
}
