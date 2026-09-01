package com.lifeline.lifeline_service.emergencycontact.repository;

import com.lifeline.lifeline_service.emergencycontact.entity.EmergencyContact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmergencyContactRepository extends JpaRepository<EmergencyContact, Long> {
    List<EmergencyContact> findByPatientIdOrderByPriorityAsc(Long patientId);
    Optional<EmergencyContact> findByContactIdAndPatientId(Long contactId, Long patientId);
}
