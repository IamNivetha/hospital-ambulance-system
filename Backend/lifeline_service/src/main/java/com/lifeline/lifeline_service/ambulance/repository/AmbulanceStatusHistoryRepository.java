package com.lifeline.lifeline_service.ambulance.repository;

import com.lifeline.lifeline_service.ambulance.entity.AmbulanceStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AmbulanceStatusHistoryRepository extends JpaRepository<AmbulanceStatusHistory, String> {
    List<AmbulanceStatusHistory> findByAmbulanceIdOrderByChangedAtDesc(String ambulanceId);
}
