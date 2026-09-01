package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.NgoServiceDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NgoServiceDetailRepository extends JpaRepository<NgoServiceDetail, Long> {
    Optional<NgoServiceDetail> findByOrganizationId(String organizationId);
}
