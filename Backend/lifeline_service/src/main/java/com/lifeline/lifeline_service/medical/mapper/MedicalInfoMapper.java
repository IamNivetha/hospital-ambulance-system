package com.lifeline.lifeline_service.medical.mapper;

import com.lifeline.lifeline_service.medical.dto.MedicalInfoRequest;
import com.lifeline.lifeline_service.medical.dto.MedicalInfoResponse;
import com.lifeline.lifeline_service.medical.entity.PatientMedicalInformation;
import org.springframework.stereotype.Component;

@Component
public class MedicalInfoMapper {

    public PatientMedicalInformation toEntity(MedicalInfoRequest request, Long patientId) {
        return PatientMedicalInformation.builder()
                .patientId(patientId)
                .bloodGroup(request.getBloodGroup())
                .allergies(request.getAllergies())
                .chronicConditions(request.getChronicConditions())
                .medications(request.getMedications())
                .insurance(request.getInsurance())
                .notes(request.getNotes())
                .shareWithHospital(request.getShareWithHospital() == null || request.getShareWithHospital())
                .build();
    }

    public void updateEntity(PatientMedicalInformation info, MedicalInfoRequest request) {
        info.setBloodGroup(request.getBloodGroup());
        info.setAllergies(request.getAllergies());
        info.setChronicConditions(request.getChronicConditions());
        info.setMedications(request.getMedications());
        info.setInsurance(request.getInsurance());
        info.setNotes(request.getNotes());
        if (request.getShareWithHospital() != null) {
            info.setShareWithHospital(request.getShareWithHospital());
        }
    }

    public MedicalInfoResponse toResponse(PatientMedicalInformation info) {
        return MedicalInfoResponse.builder()
                .medicalInfoId(info.getMedicalInfoId())
                .patientId(info.getPatientId())
                .bloodGroup(info.getBloodGroup())
                .allergies(info.getAllergies())
                .chronicConditions(info.getChronicConditions())
                .medications(info.getMedications())
                .insurance(info.getInsurance())
                .notes(info.getNotes())
                .shareWithHospital(info.getShareWithHospital())
                .updatedAt(info.getUpdatedAt())
                .build();
    }
}
