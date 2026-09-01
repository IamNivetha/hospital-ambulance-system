package com.lifeline.lifeline_service.ambulance.repository;

import com.lifeline.lifeline_service.ambulance.entity.AmbulanceDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AmbulanceDocumentRepository extends JpaRepository<AmbulanceDocument, String> {

    List<AmbulanceDocument> findByAmbulanceIdAndIsDeletedFalse(String ambulanceId);

    Optional<AmbulanceDocument> findByDocumentIdAndIsDeletedFalse(String documentId);

    @Query(value = "SELECT driver_id FROM drivers WHERE user_id = :userId", nativeQuery = true)
    Optional<String> findDriverIdByUserId(@Param("userId") Long userId);

    @Query(value = "SELECT organization_id FROM drivers WHERE driver_id = :driverId", nativeQuery = true)
    Optional<String> findDriverOrgId(@Param("driverId") String driverId);
}
