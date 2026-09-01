package com.lifeline.lifeline_service.medical.service;

import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.medical.dto.MedicalInfoRequest;
import com.lifeline.lifeline_service.medical.dto.MedicalInfoResponse;
import com.lifeline.lifeline_service.medical.entity.PatientMedicalInformation;
import com.lifeline.lifeline_service.medical.mapper.MedicalInfoMapper;
import com.lifeline.lifeline_service.medical.repository.PatientMedicalInformationRepository;
import com.lifeline.lifeline_service.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * patient_medical_information uses soft deletion by design (is_deleted /
 * deleted_at) so medical history is never physically removed. Reads only ever
 * surface a non-deleted row; delete() flips the flag instead of issuing a
 * DELETE, and a subsequent upsert() on a soft-deleted row revives it.
 */
@Service
@RequiredArgsConstructor
public class MedicalInfoService {

    private final PatientMedicalInformationRepository medicalInfoRepository;
    private final PatientRepository patientRepository;
    private final MedicalInfoMapper medicalInfoMapper;

    @Transactional(readOnly = true)
    public MedicalInfoResponse getForUser(Long userId) {
        Long patientId = resolvePatientId(userId);
        PatientMedicalInformation info = medicalInfoRepository.findByPatientIdAndIsDeletedFalse(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("No medical information on file yet"));
        return medicalInfoMapper.toResponse(info);
    }

    @Transactional
    public MedicalInfoResponse upsert(Long userId, MedicalInfoRequest request) {
        Long patientId = resolvePatientId(userId);

        PatientMedicalInformation info = medicalInfoRepository.findByPatientId(patientId)
                .map(existing -> {
                    medicalInfoMapper.updateEntity(existing, request);
                    existing.setIsDeleted(false);
                    existing.setDeletedAt(null);
                    return existing;
                })
                .orElseGet(() -> medicalInfoMapper.toEntity(request, patientId));

        return medicalInfoMapper.toResponse(medicalInfoRepository.save(info));
    }

    @Transactional
    public void softDelete(Long userId) {
        Long patientId = resolvePatientId(userId);
        PatientMedicalInformation info = medicalInfoRepository.findByPatientIdAndIsDeletedFalse(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("No medical information on file yet"));

        info.setIsDeleted(true);
        info.setDeletedAt(LocalDateTime.now());
        medicalInfoRepository.save(info);
    }

    private Long resolvePatientId(Long userId) {
        return patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found for current user"))
                .getPatientId();
    }
}
