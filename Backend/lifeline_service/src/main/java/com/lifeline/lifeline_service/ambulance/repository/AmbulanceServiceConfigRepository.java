package com.lifeline.lifeline_service.ambulance.repository;

import com.lifeline.lifeline_service.ambulance.entity.AmbulanceServiceConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AmbulanceServiceConfigRepository extends JpaRepository<AmbulanceServiceConfig, Long> {
    Optional<AmbulanceServiceConfig> findByOrganizationId(String organizationId);
    boolean existsByOrganizationId(String organizationId);
}
