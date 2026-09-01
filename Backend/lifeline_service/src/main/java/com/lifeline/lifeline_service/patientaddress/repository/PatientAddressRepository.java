package com.lifeline.lifeline_service.patientaddress.repository;

import com.lifeline.lifeline_service.patientaddress.entity.PatientAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PatientAddressRepository extends JpaRepository<PatientAddress, Long> {
    List<PatientAddress> findByPatientIdOrderByIsDefaultDescAddressIdDesc(Long patientId);
    Optional<PatientAddress> findByAddressIdAndPatientId(Long addressId, Long patientId);
    Optional<PatientAddress> findByPatientIdAndIsDefaultTrue(Long patientId);
}
