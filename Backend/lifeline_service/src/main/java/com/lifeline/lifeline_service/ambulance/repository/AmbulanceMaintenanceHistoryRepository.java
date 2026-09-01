package com.lifeline.lifeline_service.ambulance.repository;

import com.lifeline.lifeline_service.ambulance.entity.AmbulanceMaintenanceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AmbulanceMaintenanceHistoryRepository extends JpaRepository<AmbulanceMaintenanceHistory, String> {
    List<AmbulanceMaintenanceHistory> findByAmbulanceIdOrderByMaintenanceDateDesc(String ambulanceId);
}
