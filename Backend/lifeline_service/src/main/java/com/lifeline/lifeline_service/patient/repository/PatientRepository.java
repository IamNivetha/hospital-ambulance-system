package com.lifeline.lifeline_service.patient.repository;

import com.lifeline.lifeline_service.patient.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByUserId(Long userId);
    Optional<Patient> findByPublicId(String publicId);
    boolean existsByUserId(Long userId);
    boolean existsByPhone(String phone);
}
