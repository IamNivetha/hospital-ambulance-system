package com.lifeline.lifeline_service.driver.mapper;

import com.lifeline.lifeline_service.driver.dto.DriverRequest;
import com.lifeline.lifeline_service.driver.dto.DriverResponse;
import com.lifeline.lifeline_service.driver.entity.Driver;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class DriverMapper {

    public Driver toEntity(DriverRequest request, Long userId) {
        if (request == null) return null;

        String aadhar = request.getAadharNumber();
        String aadharHash = hashAadhar(aadhar);
        String aadharLast4 = getLast4(aadhar);

        return Driver.builder()
                .userId(userId)
                .organizationId(request.getOrganizationId())
                .name(request.getName())
                .dateOfBirth(request.getDateOfBirth())
                .aadharHash(aadharHash)
                .aadharLast4(aadharLast4)
                .phone(request.getPhone())
                .email(request.getEmail())
                .gender(request.getGender())
                .bloodGroup(request.getBloodGroup())
                .profilePhotoUrl(request.getProfilePhotoUrl())
                .ambulanceType(request.getAmbulanceType())
                .totalDrivingExperienceYears(request.getTotalDrivingExperienceYears())
                .ambulanceDrivingExperienceYears(request.getAmbulanceDrivingExperienceYears())
                .emergencyMedicalTraining(Boolean.TRUE.equals(request.getEmergencyMedicalTraining()))
                .firstAidCertified(Boolean.TRUE.equals(request.getFirstAidCertified()))
                .panNumber(request.getPanNumber())
                .build();
    }

    public void updateEntity(Driver entity, DriverRequest request) {
        if (entity == null || request == null) return;

        String aadhar = request.getAadharNumber();
        entity.setAadharHash(hashAadhar(aadhar));
        entity.setAadharLast4(getLast4(aadhar));

        entity.setOrganizationId(request.getOrganizationId());
        entity.setName(request.getName());
        entity.setDateOfBirth(request.getDateOfBirth());
        entity.setPhone(request.getPhone());
        entity.setEmail(request.getEmail());
        entity.setGender(request.getGender());
        entity.setBloodGroup(request.getBloodGroup());
        entity.setProfilePhotoUrl(request.getProfilePhotoUrl());
        entity.setAmbulanceType(request.getAmbulanceType());
        entity.setTotalDrivingExperienceYears(request.getTotalDrivingExperienceYears());
        entity.setAmbulanceDrivingExperienceYears(request.getAmbulanceDrivingExperienceYears());
        entity.setEmergencyMedicalTraining(Boolean.TRUE.equals(request.getEmergencyMedicalTraining()));
        entity.setFirstAidCertified(Boolean.TRUE.equals(request.getFirstAidCertified()));
        entity.setPanNumber(request.getPanNumber());
    }

    public DriverResponse toResponse(Driver entity) {
        if (entity == null) return null;

        return DriverResponse.builder()
                .driverId(entity.getDriverId())
                .userId(entity.getUserId())
                .organizationId(entity.getOrganizationId())
                .name(entity.getName())
                .dateOfBirth(entity.getDateOfBirth())
                .aadharLast4(entity.getAadharLast4())
                .phone(entity.getPhone())
                .email(entity.getEmail())
                .gender(entity.getGender())
                .bloodGroup(entity.getBloodGroup())
                .profilePhotoUrl(entity.getProfilePhotoUrl())
                .ambulanceType(entity.getAmbulanceType())
                .totalDrivingExperienceYears(entity.getTotalDrivingExperienceYears())
                .ambulanceDrivingExperienceYears(entity.getAmbulanceDrivingExperienceYears())
                .emergencyMedicalTraining(entity.isEmergencyMedicalTraining())
                .firstAidCertified(entity.isFirstAidCertified())
                .panNumber(entity.getPanNumber())
                .registrationStatus(entity.getRegistrationStatus())
                .status(entity.getStatus())
                .rejectionReason(entity.getRejectionReason())
                .createdAt(entity.getCreatedAt())
                .appRegisteredAt(entity.getAppRegisteredAt())
                .build();
    }

    private String hashAadhar(String rawAadhar) {
        if (rawAadhar == null) return null;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawAadhar.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to hash Aadhar number", e);
        }
    }

    private String getLast4(String rawAadhar) {
        if (rawAadhar == null || rawAadhar.length() < 4) return null;
        return rawAadhar.substring(rawAadhar.length() - 4);
    }
}
