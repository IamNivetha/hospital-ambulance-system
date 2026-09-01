package com.lifeline.lifeline_service.ambulance.repository;

import com.lifeline.lifeline_service.ambulance.entity.AmbulanceFleetCount;
import com.lifeline.lifeline_service.ambulance.enums.FleetAmbulanceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AmbulanceFleetCountRepository extends JpaRepository<AmbulanceFleetCount, Long> {

    List<AmbulanceFleetCount> findByOrganizationId(String organizationId);

    Optional<AmbulanceFleetCount> findByOrganizationIdAndFleetCountId(
            String organizationId,
            Long fleetCountId
    );

    boolean existsByOrganizationIdAndAmbulanceType(
            String organizationId,
            FleetAmbulanceType ambulanceType
    );
}
