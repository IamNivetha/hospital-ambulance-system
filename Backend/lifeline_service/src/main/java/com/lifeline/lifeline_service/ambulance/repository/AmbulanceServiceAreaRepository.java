package com.lifeline.lifeline_service.ambulance.repository;

import com.lifeline.lifeline_service.ambulance.entity.AmbulanceServiceArea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AmbulanceServiceAreaRepository extends JpaRepository<AmbulanceServiceArea, Long> {

    Optional<AmbulanceServiceArea> findByOrganizationId(String organizationId);

    boolean existsByOrganizationId(String organizationId);
}
