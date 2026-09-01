package com.lifeline.lifeline_service.organization.mapper;

import com.lifeline.lifeline_service.organization.dto.OrganizationDocumentResponse;
import com.lifeline.lifeline_service.organization.dto.OrganizationRequest;
import com.lifeline.lifeline_service.organization.dto.OrganizationResponse;
import com.lifeline.lifeline_service.organization.dto.OrganizationRegistrationResponse;
import com.lifeline.lifeline_service.organization.dto.RegistrationDocumentResponse;
import com.lifeline.lifeline_service.organization.dto.RegistrationReviewHistoryResponse;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.entity.OrganizationDocument;
import com.lifeline.lifeline_service.organization.entity.OrganizationRegistrationRequest;
import com.lifeline.lifeline_service.organization.entity.OrganizationRegistrationDocument;
import com.lifeline.lifeline_service.organization.entity.OrganizationRegistrationReviewHistory;
import com.lifeline.lifeline_service.organization.entity.OrganizationRegistrationAmbulanceServiceConfig;
import com.lifeline.lifeline_service.organization.entity.OrganizationRegistrationPaymentMode;
import com.lifeline.lifeline_service.organization.entity.OrganizationRegistrationFleetCount;
import com.lifeline.lifeline_service.organization.entity.OrganizationRegistrationServiceArea;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.organization.enums.RegistrationStatus;
import org.springframework.stereotype.Component;

@Component
public class OrganizationMapper {

    public Organization toEntity(OrganizationRequest request, Long userId) {
        return Organization.builder()
                .userId(userId)
                .orgType(request.getOrgType())
                .providerSubtype(request.getProviderSubtype())
                .name(request.getName())
                .registrationNumber(request.getRegistrationNumber())
                .hospitalType(request.getHospitalType())
                .hospitalSpecialization(request.getHospitalSpecialization())
                .primaryPhone(request.getPrimaryPhone())
                .alternatePhone(request.getAlternatePhone())
                .emergencyHotline(request.getEmergencyHotline())
                .email(request.getEmail())
                .website(request.getWebsite())
                .yearEstablished(request.getYearEstablished())
                .contactPersonName(request.getContactPersonName())
                .contactPersonDesignation(request.getContactPersonDesignation())
                .gstNumber(request.getGstNumber())
                .facebookUrl(request.getFacebookUrl())
                .twitterUrl(request.getTwitterUrl())
                .instagramUrl(request.getInstagramUrl())
                .addressLine1(request.getAddressLine1())
                .addressLine2(request.getAddressLine2())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .hasAmbulanceService((request.getOrgType() == OrgType.ambulance_provider) || (request.getHasAmbulanceService() != null ? request.getHasAmbulanceService() : false))
                .ambulanceAvailableForLifeline(request.getAmbulanceAvailableForLifeline() != null ? request.getAmbulanceAvailableForLifeline() : false)
                .build();
    }

    public void updateEntity(Organization org, OrganizationRequest request) {
        org.setOrgType(request.getOrgType());
        org.setProviderSubtype(request.getProviderSubtype());
        org.setName(request.getName());
        org.setRegistrationNumber(request.getRegistrationNumber());
        org.setHospitalType(request.getHospitalType());
        org.setHospitalSpecialization(request.getHospitalSpecialization());
        org.setPrimaryPhone(request.getPrimaryPhone());
        org.setAlternatePhone(request.getAlternatePhone());
        org.setEmergencyHotline(request.getEmergencyHotline());
        org.setEmail(request.getEmail());
        org.setWebsite(request.getWebsite());
        org.setYearEstablished(request.getYearEstablished());
        org.setContactPersonName(request.getContactPersonName());
        org.setContactPersonDesignation(request.getContactPersonDesignation());
        org.setGstNumber(request.getGstNumber());
        org.setFacebookUrl(request.getFacebookUrl());
        org.setTwitterUrl(request.getTwitterUrl());
        org.setInstagramUrl(request.getInstagramUrl());
        org.setAddressLine1(request.getAddressLine1());
        org.setAddressLine2(request.getAddressLine2());
        org.setCity(request.getCity());
        org.setState(request.getState());
        org.setPincode(request.getPincode());
        org.setLatitude(request.getLatitude());
        org.setLongitude(request.getLongitude());
        boolean isAmbProvider = request.getOrgType() == OrgType.ambulance_provider;
        org.setHasAmbulanceService(isAmbProvider || (request.getHasAmbulanceService() != null ? request.getHasAmbulanceService() : org.getHasAmbulanceService()));
        if (request.getAmbulanceAvailableForLifeline() != null) {
            org.setAmbulanceAvailableForLifeline(request.getAmbulanceAvailableForLifeline());
        }
    }

    public OrganizationResponse toResponse(Organization org) {
        return OrganizationResponse.builder()
                .organizationId(org.getOrganizationId())
                .userId(org.getUserId())
                .orgType(org.getOrgType())
                .providerSubtype(org.getProviderSubtype())
                .name(org.getName())
                .registrationNumber(org.getRegistrationNumber())
                .hospitalType(org.getHospitalType())
                .hospitalSpecialization(org.getHospitalSpecialization())
                .primaryPhone(org.getPrimaryPhone())
                .alternatePhone(org.getAlternatePhone())
                .emergencyHotline(org.getEmergencyHotline())
                .email(org.getEmail())
                .website(org.getWebsite())
                .yearEstablished(org.getYearEstablished())
                .contactPersonName(org.getContactPersonName())
                .contactPersonDesignation(org.getContactPersonDesignation())
                .gstNumber(org.getGstNumber())
                .facebookUrl(org.getFacebookUrl())
                .twitterUrl(org.getTwitterUrl())
                .instagramUrl(org.getInstagramUrl())
                .addressLine1(org.getAddressLine1())
                .addressLine2(org.getAddressLine2())
                .city(org.getCity())
                .state(org.getState())
                .pincode(org.getPincode())
                .latitude(org.getLatitude())
                .longitude(org.getLongitude())
                .hasAmbulanceService(org.getHasAmbulanceService())
                .ambulanceAvailableForLifeline(org.getAmbulanceAvailableForLifeline())
                .orgCode(org.getOrgCode())
                .verificationStatus(org.getVerificationStatus())
                .rejectionReason(org.getRejectionReason())
                .createdAt(org.getCreatedAt())
                .updatedAt(org.getUpdatedAt())
                .build();
    }

    public OrganizationDocumentResponse toDocumentResponse(OrganizationDocument doc) {
        return OrganizationDocumentResponse.builder()
                .documentId(doc.getDocumentId())
                .organizationId(doc.getOrganizationId())
                .documentType(doc.getDocumentType())
                .fileName(doc.getFileName())
                .documentUrl(doc.getCloudinaryUrl())
                .contentType(doc.getContentType())
                .fileSizeBytes(doc.getFileSizeBytes())
                .verificationStatus(doc.getVerificationStatus())
                .rejectionReason(doc.getRejectionReason())
                .uploadedAt(doc.getUploadedAt())
                .verifiedAt(doc.getVerifiedAt())
                .build();
    }

    public OrganizationRegistrationRequest toRegistrationEntity(OrganizationRequest request, Long userId) {
        return OrganizationRegistrationRequest.builder()
                .userId(userId)
                .orgType(request.getOrgType())
                .providerSubtype(request.getProviderSubtype())
                .name(request.getName())
                .registrationNumber(request.getRegistrationNumber())
                .hospitalType(request.getHospitalType())
                .hospitalSpecialization(request.getHospitalSpecialization())
                .primaryPhone(request.getPrimaryPhone())
                .alternatePhone(request.getAlternatePhone())
                .emergencyHotline(request.getEmergencyHotline())
                .email(request.getEmail())
                .website(request.getWebsite())
                .yearEstablished(request.getYearEstablished())
                .contactPersonName(request.getContactPersonName())
                .contactPersonDesignation(request.getContactPersonDesignation())
                .gstNumber(request.getGstNumber())
                .facebookUrl(request.getFacebookUrl())
                .twitterUrl(request.getTwitterUrl())
                .instagramUrl(request.getInstagramUrl())
                .addressLine1(request.getAddressLine1())
                .addressLine2(request.getAddressLine2())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .hasAmbulanceService((request.getOrgType() == OrgType.ambulance_provider) || (request.getHasAmbulanceService() != null ? request.getHasAmbulanceService() : false))
                .ambulanceAvailableForLifeline(request.getAmbulanceAvailableForLifeline() != null ? request.getAmbulanceAvailableForLifeline() : false)
                .build();
    }

    public void updateRegistrationEntity(OrganizationRegistrationRequest org, OrganizationRequest request) {
        org.setOrgType(request.getOrgType());
        org.setProviderSubtype(request.getProviderSubtype());
        org.setName(request.getName());
        org.setRegistrationNumber(request.getRegistrationNumber());
        org.setHospitalType(request.getHospitalType());
        org.setHospitalSpecialization(request.getHospitalSpecialization());
        org.setPrimaryPhone(request.getPrimaryPhone());
        org.setAlternatePhone(request.getAlternatePhone());
        org.setEmergencyHotline(request.getEmergencyHotline());
        org.setEmail(request.getEmail());
        org.setWebsite(request.getWebsite());
        org.setYearEstablished(request.getYearEstablished());
        org.setContactPersonName(request.getContactPersonName());
        org.setContactPersonDesignation(request.getContactPersonDesignation());
        org.setGstNumber(request.getGstNumber());
        org.setFacebookUrl(request.getFacebookUrl());
        org.setTwitterUrl(request.getTwitterUrl());
        org.setInstagramUrl(request.getInstagramUrl());
        org.setAddressLine1(request.getAddressLine1());
        org.setAddressLine2(request.getAddressLine2());
        org.setCity(request.getCity());
        org.setState(request.getState());
        org.setPincode(request.getPincode());
        org.setLatitude(request.getLatitude());
        org.setLongitude(request.getLongitude());
        boolean isAmbProvider = request.getOrgType() == OrgType.ambulance_provider;
        org.setHasAmbulanceService(isAmbProvider || (request.getHasAmbulanceService() != null ? request.getHasAmbulanceService() : org.getHasAmbulanceService()));
        if (request.getAmbulanceAvailableForLifeline() != null) {
            org.setAmbulanceAvailableForLifeline(request.getAmbulanceAvailableForLifeline());
        }
    }

    public OrganizationRegistrationResponse toRegistrationResponse(OrganizationRegistrationRequest org) {
        return OrganizationRegistrationResponse.builder()
                .registrationRequestId(org.getRegistrationRequestId())
                .userId(org.getUserId())
                .orgType(org.getOrgType())
                .providerSubtype(org.getProviderSubtype())
                .name(org.getName())
                .registrationNumber(org.getRegistrationNumber())
                .hospitalType(org.getHospitalType())
                .hospitalSpecialization(org.getHospitalSpecialization())
                .primaryPhone(org.getPrimaryPhone())
                .alternatePhone(org.getAlternatePhone())
                .emergencyHotline(org.getEmergencyHotline())
                .email(org.getEmail())
                .website(org.getWebsite())
                .yearEstablished(org.getYearEstablished())
                .contactPersonName(org.getContactPersonName())
                .contactPersonDesignation(org.getContactPersonDesignation())
                .gstNumber(org.getGstNumber())
                .facebookUrl(org.getFacebookUrl())
                .twitterUrl(org.getTwitterUrl())
                .instagramUrl(org.getInstagramUrl())
                .addressLine1(org.getAddressLine1())
                .addressLine2(org.getAddressLine2())
                .city(org.getCity())
                .state(org.getState())
                .pincode(org.getPincode())
                .latitude(org.getLatitude())
                .longitude(org.getLongitude())
                .hasAmbulanceService(org.getHasAmbulanceService())
                .ambulanceAvailableForLifeline(org.getAmbulanceAvailableForLifeline())
                .orgCode(org.getOrgCode())
                .status(org.getStatus())
                .rejectionReason(org.getRejectionReason())
                .approvedOrganizationId(org.getStatus() == RegistrationStatus.APPROVED ? org.getApprovedOrganizationId() : null)
                .createdAt(org.getCreatedAt())
                .updatedAt(org.getUpdatedAt())
                .build();
    }

    public RegistrationDocumentResponse toRegistrationDocumentResponse(OrganizationRegistrationDocument doc) {
        return RegistrationDocumentResponse.builder()
                .documentId(doc.getDocumentId())
                .registrationRequestId(doc.getRegistrationRequestId())
                .documentType(doc.getDocumentType())
                .fileName(doc.getFileName())
                .documentUrl(doc.getCloudinaryUrl())
                .contentType(doc.getContentType())
                .fileSizeBytes(doc.getFileSizeBytes())
                .verificationStatus(doc.getVerificationStatus())
                .rejectionReason(doc.getRejectionReason())
                .uploadedAt(doc.getUploadedAt())
                .verifiedAt(doc.getVerifiedAt())
                .build();
    }

    public RegistrationReviewHistoryResponse toReviewHistoryResponse(OrganizationRegistrationReviewHistory history) {
        return RegistrationReviewHistoryResponse.builder()
                .reviewId(history.getReviewId())
                .registrationRequestId(history.getRegistrationRequestId())
                .reviewedBy(history.getReviewedBy())
                .action(history.getAction())
                .reason(history.getReason())
                .reviewedAt(history.getReviewedAt())
                .build();
    }

    public Organization toOrganizationFromRegistration(OrganizationRegistrationRequest reg, String organizationId) {
        return Organization.builder()
                .organizationId(organizationId)
                .userId(reg.getUserId())
                .orgType(reg.getOrgType())
                .providerSubtype(reg.getProviderSubtype())
                .name(reg.getName())
                .registrationNumber(reg.getRegistrationNumber())
                .hospitalType(reg.getHospitalType())
                .hospitalSpecialization(reg.getHospitalSpecialization())
                .primaryPhone(reg.getPrimaryPhone())
                .alternatePhone(reg.getAlternatePhone())
                .emergencyHotline(reg.getEmergencyHotline())
                .email(reg.getEmail())
                .website(reg.getWebsite())
                .yearEstablished(reg.getYearEstablished())
                .contactPersonName(reg.getContactPersonName())
                .contactPersonDesignation(reg.getContactPersonDesignation())
                .gstNumber(reg.getGstNumber())
                .facebookUrl(reg.getFacebookUrl())
                .twitterUrl(reg.getTwitterUrl())
                .instagramUrl(reg.getInstagramUrl())
                .addressLine1(reg.getAddressLine1())
                .addressLine2(reg.getAddressLine2())
                .city(reg.getCity())
                .state(reg.getState())
                .pincode(reg.getPincode())
                .latitude(reg.getLatitude())
                .longitude(reg.getLongitude())
                .hasAmbulanceService(reg.getHasAmbulanceService())
                .ambulanceAvailableForLifeline(reg.getAmbulanceAvailableForLifeline())
                .orgCode(reg.getOrgCode())
                .build();
    }

    // ==================================================================
    // NEW REGISTRATION AMBULANCE MAPPINGS
    // ==================================================================

    private final tools.jackson.databind.ObjectMapper objectMapper = new tools.jackson.databind.ObjectMapper();

    private String writeJson(java.util.List<String> list) {
        if (list == null) return null;
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize specificAreas list to JSON", e);
        }
    }

    @SuppressWarnings("unchecked")
    private java.util.List<String> readJson(String json) {
        if (json == null) return null;
        try {
            return objectMapper.readValue(json, java.util.List.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize JSON to specificAreas list", e);
        }
    }

    public OrganizationRegistrationAmbulanceServiceConfig toRegistrationAmbulanceConfigEntity(
            com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceConfigRequest request,
            String registrationRequestId
    ) {
        if (request == null) return null;
        return OrganizationRegistrationAmbulanceServiceConfig.builder()
                .registrationRequestId(registrationRequestId)
                .providesAmbulanceService(request.getProvidesAmbulanceService())
                .service24x7(request.getService24x7())
                .operatingFrom(request.getOperatingFrom())
                .operatingTo(request.getOperatingTo())
                .serviceRadiusKm(request.getServiceRadiusKm())
                .averageResponseTimeMinutes(request.getAverageResponseTimeMinutes())
                .baseFare(request.getBaseFare())
                .perKmCharge(request.getPerKmCharge())
                .waitingCharge(request.getWaitingCharge())
                .oxygenEquipmentCharge(request.getOxygenEquipmentCharge())
                .ventilatorEquipmentCharge(request.getVentilatorEquipmentCharge())
                .otherEquipmentCharge(request.getOtherEquipmentCharge())
                .ambulanceEmergencyHelpline(request.getAmbulanceEmergencyHelpline())
                .financialAidAvailable(request.getFinancialAidAvailable())
                .financialAidMaxAmount(request.getFinancialAidMaxAmount())
                .eligibilityCriteria(request.getEligibilityCriteria())
                .build();
    }

    public OrganizationRegistrationPaymentMode toRegistrationPaymentModeEntity(
            com.lifeline.lifeline_service.ambulance.dto.AmbulancePaymentModeRequest request,
            String registrationRequestId
    ) {
        if (request == null) return null;
        return OrganizationRegistrationPaymentMode.builder()
                .registrationRequestId(registrationRequestId)
                .paymentMode(request.getPaymentMode())
                .otherPaymentMode(request.getOtherPaymentMode())
                .isEnabled(request.getIsEnabled())
                .build();
    }

    public OrganizationRegistrationFleetCount toRegistrationFleetCountEntity(
            com.lifeline.lifeline_service.ambulance.dto.AmbulanceFleetCountRequest request,
            String registrationRequestId
    ) {
        if (request == null) return null;
        return OrganizationRegistrationFleetCount.builder()
                .registrationRequestId(registrationRequestId)
                .ambulanceType(request.getAmbulanceType())
                .ambulanceTypeOther(request.getAmbulanceTypeOther())
                .fleetCount(request.getFleetCount())
                .build();
    }

    public OrganizationRegistrationServiceArea toRegistrationServiceAreaEntity(
            com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceAreaRequest request,
            String registrationRequestId
    ) {
        if (request == null) return null;
        return OrganizationRegistrationServiceArea.builder()
                .registrationRequestId(registrationRequestId)
                .coverageType(request.getCoverageType())
                .specificAreas(writeJson(request.getSpecificAreas()))
                .build();
    }

    // Response DTO Mappings

    public com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceConfigResponse toRegistrationAmbulanceConfigResponse(
            OrganizationRegistrationAmbulanceServiceConfig entity
    ) {
        if (entity == null) return null;
        return com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceConfigResponse.builder()
                .serviceConfigId(entity.getServiceConfigId())
                .organizationId(null) // Request stage has no organizationId
                .providesAmbulanceService(entity.getProvidesAmbulanceService())
                .service24x7(entity.getService24x7())
                .operatingFrom(entity.getOperatingFrom())
                .operatingTo(entity.getOperatingTo())
                .serviceRadiusKm(entity.getServiceRadiusKm())
                .averageResponseTimeMinutes(entity.getAverageResponseTimeMinutes())
                .baseFare(entity.getBaseFare())
                .perKmCharge(entity.getPerKmCharge())
                .waitingCharge(entity.getWaitingCharge())
                .oxygenEquipmentCharge(entity.getOxygenEquipmentCharge())
                .ventilatorEquipmentCharge(entity.getVentilatorEquipmentCharge())
                .otherEquipmentCharge(entity.getOtherEquipmentCharge())
                .ambulanceEmergencyHelpline(entity.getAmbulanceEmergencyHelpline())
                .financialAidAvailable(entity.getFinancialAidAvailable())
                .financialAidMaxAmount(entity.getFinancialAidMaxAmount())
                .eligibilityCriteria(entity.getEligibilityCriteria())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public com.lifeline.lifeline_service.ambulance.dto.AmbulancePaymentModeResponse toRegistrationPaymentModeResponse(
            OrganizationRegistrationPaymentMode entity
    ) {
        if (entity == null) return null;
        return com.lifeline.lifeline_service.ambulance.dto.AmbulancePaymentModeResponse.builder()
                .paymentModeId(entity.getPaymentModeId())
                .organizationId(null)
                .paymentMode(entity.getPaymentMode())
                .otherPaymentMode(entity.getOtherPaymentMode())
                .isEnabled(entity.getIsEnabled())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public com.lifeline.lifeline_service.ambulance.dto.AmbulanceFleetCountResponse toRegistrationFleetCountResponse(
            OrganizationRegistrationFleetCount entity
    ) {
        if (entity == null) return null;
        return com.lifeline.lifeline_service.ambulance.dto.AmbulanceFleetCountResponse.builder()
                .fleetCountId(entity.getFleetCountId())
                .organizationId(null)
                .ambulanceType(entity.getAmbulanceType())
                .ambulanceTypeOther(entity.getAmbulanceTypeOther())
                .fleetCount(entity.getFleetCount())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceAreaResponse toRegistrationServiceAreaResponse(
            OrganizationRegistrationServiceArea entity
    ) {
        if (entity == null) return null;
        return com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceAreaResponse.builder()
                .serviceAreaId(entity.getServiceAreaId())
                .organizationId(null)
                .coverageType(entity.getCoverageType())
                .specificAreas(readJson(entity.getSpecificAreas()))
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    // Final Copy Entity Mappings (On Approval)

    public com.lifeline.lifeline_service.ambulance.entity.AmbulanceServiceConfig toAmbulanceServiceConfig(
            OrganizationRegistrationAmbulanceServiceConfig regConfig,
            String organizationId
    ) {
        if (regConfig == null) return null;
        return com.lifeline.lifeline_service.ambulance.entity.AmbulanceServiceConfig.builder()
                .organizationId(organizationId)
                .providesAmbulanceService(regConfig.getProvidesAmbulanceService())
                .service24x7(regConfig.getService24x7())
                .operatingFrom(regConfig.getOperatingFrom())
                .operatingTo(regConfig.getOperatingTo())
                .serviceRadiusKm(regConfig.getServiceRadiusKm())
                .averageResponseTimeMinutes(regConfig.getAverageResponseTimeMinutes())
                .baseFare(regConfig.getBaseFare())
                .perKmCharge(regConfig.getPerKmCharge())
                .waitingCharge(regConfig.getWaitingCharge())
                .oxygenEquipmentCharge(regConfig.getOxygenEquipmentCharge())
                .ventilatorEquipmentCharge(regConfig.getVentilatorEquipmentCharge())
                .otherEquipmentCharge(regConfig.getOtherEquipmentCharge())
                .ambulanceEmergencyHelpline(regConfig.getAmbulanceEmergencyHelpline())
                .financialAidAvailable(regConfig.getFinancialAidAvailable())
                .financialAidMaxAmount(regConfig.getFinancialAidMaxAmount())
                .eligibilityCriteria(regConfig.getEligibilityCriteria())
                .build();
    }

    public com.lifeline.lifeline_service.ambulance.entity.AmbulancePaymentMode toAmbulancePaymentMode(
            OrganizationRegistrationPaymentMode regPay,
            String organizationId
    ) {
        if (regPay == null) return null;
        return com.lifeline.lifeline_service.ambulance.entity.AmbulancePaymentMode.builder()
                .organizationId(organizationId)
                .paymentMode(regPay.getPaymentMode())
                .otherPaymentMode(regPay.getOtherPaymentMode())
                .isEnabled(regPay.getIsEnabled())
                .build();
    }

    public com.lifeline.lifeline_service.ambulance.entity.AmbulanceFleetCount toAmbulanceFleetCount(
            OrganizationRegistrationFleetCount regFleet,
            String organizationId
    ) {
        if (regFleet == null) return null;
        return com.lifeline.lifeline_service.ambulance.entity.AmbulanceFleetCount.builder()
                .organizationId(organizationId)
                .ambulanceType(regFleet.getAmbulanceType())
                .ambulanceTypeOther(regFleet.getAmbulanceTypeOther())
                .fleetCount(regFleet.getFleetCount())
                .build();
    }

    public com.lifeline.lifeline_service.ambulance.entity.AmbulanceServiceArea toAmbulanceServiceArea(
            OrganizationRegistrationServiceArea regArea,
            String organizationId
    ) {
        if (regArea == null) return null;
        return com.lifeline.lifeline_service.ambulance.entity.AmbulanceServiceArea.builder()
                .organizationId(organizationId)
                .coverageType(regArea.getCoverageType())
                .specificAreas(regArea.getSpecificAreas())
                .build();
    }
}
