package com.lifeline.lifeline_service.ambulance.repository;

import com.lifeline.lifeline_service.ambulance.entity.Ambulance;
import com.lifeline.lifeline_service.ambulance.enums.AmbulanceStatus;
import com.lifeline.lifeline_service.ambulance.enums.AmbulanceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AmbulanceRepository extends JpaRepository<Ambulance, String> {

    List<Ambulance> findByOrganizationId(String organizationId);

    Optional<Ambulance> findByOrganizationIdAndAmbulanceId(String organizationId, String ambulanceId);

    boolean existsByRegistrationNumber(String registrationNumber);

    boolean existsByRegistrationNumberAndAmbulanceIdNot(String registrationNumber, String ambulanceId);

    List<Ambulance> findByOrganizationIdAndStatus(String organizationId, AmbulanceStatus status);

    List<Ambulance> findByOrganizationIdAndAmbulanceType(String organizationId, AmbulanceType ambulanceType);

    List<Ambulance> findByOrganizationIdAndStatusAndAmbulanceType(
            String organizationId,
            AmbulanceStatus status,
            AmbulanceType ambulanceType
    );

    @org.springframework.data.jpa.repository.Query(value = 
        "SELECT a.* FROM ambulances a " +
        "JOIN ambulance_current_location loc ON a.ambulance_id = loc.ambulance_id " +
        "JOIN ambulance_driver_history adh ON a.ambulance_id = adh.ambulance_id AND adh.assignment_status = 'ACTIVE' " +
        "JOIN drivers d ON adh.driver_id = d.driver_id " +
        "WHERE d.status = 'ONLINE' " +
        "AND a.status = 'available' " +
        "AND loc.updated_at >= :freshnessCutoff " +
        "AND a.ambulance_type IN :allowedTypes", 
        nativeQuery = true)
    List<Ambulance> findCandidates(
        @org.springframework.data.repository.query.Param("freshnessCutoff") java.time.LocalDateTime freshnessCutoff,
        @org.springframework.data.repository.query.Param("allowedTypes") List<String> allowedTypes
    );
}
