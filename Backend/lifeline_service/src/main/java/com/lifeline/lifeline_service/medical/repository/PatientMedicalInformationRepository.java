package com.lifeline.lifeline_service.medical.repository;

import com.lifeline.lifeline_service.medical.entity.PatientMedicalInformation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientMedicalInformationRepository extends JpaRepository<PatientMedicalInformation, Long> {
    Optional<PatientMedicalInformation> findByPatientIdAndIsDeletedFalse(Long patientId);
    Optional<PatientMedicalInformation> findByPatientId(Long patientId);
}
