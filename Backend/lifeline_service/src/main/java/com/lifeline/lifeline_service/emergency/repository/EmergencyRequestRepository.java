package com.lifeline.lifeline_service.emergency.repository;

import com.lifeline.lifeline_service.emergency.entity.EmergencyRequest;
import com.lifeline.lifeline_service.emergency.enums.EmergencyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmergencyRequestRepository extends JpaRepository<EmergencyRequest, String> {
    List<EmergencyRequest> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<EmergencyRequest> findByStatusOrderByCreatedAtDesc(EmergencyStatus status);
}
