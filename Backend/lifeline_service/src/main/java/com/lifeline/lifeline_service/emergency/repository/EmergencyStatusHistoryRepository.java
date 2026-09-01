package com.lifeline.lifeline_service.emergency.repository;

import com.lifeline.lifeline_service.emergency.entity.EmergencyStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmergencyStatusHistoryRepository extends JpaRepository<EmergencyStatusHistory, String> {
    List<EmergencyStatusHistory> findByRequestIdOrderByChangedAtDesc(String requestId);
}
