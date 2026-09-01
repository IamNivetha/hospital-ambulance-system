package com.lifeline.lifeline_service.ambulance.mapper;

import com.lifeline.lifeline_service.ambulance.dto.*;
import com.lifeline.lifeline_service.ambulance.entity.*;
import com.lifeline.lifeline_service.ambulance.enums.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AmbulanceMapper {

    // ============================================================
    // AMBULANCE SERVICE CONFIG
    // ============================================================

    public AmbulanceServiceConfig toEntity(
            AmbulanceServiceConfigRequest request,
            String organizationId
    ) {
        if (request == null) return null;
        return AmbulanceServiceConfig.builder()
                .organizationId(organizationId)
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

    public void updateEntity(
            AmbulanceServiceConfig entity,
            AmbulanceServiceConfigRequest request
    ) {
        if (entity == null || request == null) return;
        entity.setProvidesAmbulanceService(request.getProvidesAmbulanceService());
        entity.setService24x7(request.getService24x7());
        entity.setOperatingFrom(request.getOperatingFrom());
        entity.setOperatingTo(request.getOperatingTo());
        entity.setServiceRadiusKm(request.getServiceRadiusKm());
        entity.setAverageResponseTimeMinutes(request.getAverageResponseTimeMinutes());
        entity.setBaseFare(request.getBaseFare());
        entity.setPerKmCharge(request.getPerKmCharge());
        entity.setWaitingCharge(request.getWaitingCharge());
        entity.setOxygenEquipmentCharge(request.getOxygenEquipmentCharge());
        entity.setVentilatorEquipmentCharge(request.getVentilatorEquipmentCharge());
        entity.setOtherEquipmentCharge(request.getOtherEquipmentCharge());
        entity.setAmbulanceEmergencyHelpline(request.getAmbulanceEmergencyHelpline());
        entity.setFinancialAidAvailable(request.getFinancialAidAvailable());
        entity.setFinancialAidMaxAmount(request.getFinancialAidMaxAmount());
        entity.setEligibilityCriteria(request.getEligibilityCriteria());
    }

    public AmbulanceServiceConfigResponse toResponse(
            AmbulanceServiceConfig entity
    ) {
        if (entity == null) return null;
        return AmbulanceServiceConfigResponse.builder()
                .serviceConfigId(entity.getServiceConfigId())
                .organizationId(entity.getOrganizationId())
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


    // ============================================================
    // AMBULANCE PAYMENT MODES
    // ============================================================

    public AmbulancePaymentMode toEntity(
            AmbulancePaymentModeRequest request,
            String organizationId
    ) {
        if (request == null) return null;
        return AmbulancePaymentMode.builder()
                .organizationId(organizationId)
                .paymentMode(request.getPaymentMode())
                .otherPaymentMode(request.getOtherPaymentMode())
                .isEnabled(request.getIsEnabled())
                .build();
    }

    public void updateEntity(
            AmbulancePaymentMode entity,
            AmbulancePaymentModeRequest request
    ) {
        if (entity == null || request == null) return;
        entity.setPaymentMode(request.getPaymentMode());
        entity.setOtherPaymentMode(request.getOtherPaymentMode());
        entity.setIsEnabled(request.getIsEnabled());
    }

    public AmbulancePaymentModeResponse toResponse(
            AmbulancePaymentMode entity
    ) {
        if (entity == null) return null;
        return AmbulancePaymentModeResponse.builder()
                .paymentModeId(entity.getPaymentModeId())
                .organizationId(entity.getOrganizationId())
                .paymentMode(entity.getPaymentMode())
                .otherPaymentMode(entity.getOtherPaymentMode())
                .isEnabled(entity.getIsEnabled())
                .createdAt(entity.getCreatedAt())
                .build();
    }


    // ============================================================
    // AMBULANCE FLEET COUNTS
    // ============================================================

    public AmbulanceFleetCount toEntity(
            AmbulanceFleetCountRequest request,
            String organizationId
    ) {
        if (request == null) return null;
        return AmbulanceFleetCount.builder()
                .organizationId(organizationId)
                .ambulanceType(request.getAmbulanceType())
                .ambulanceTypeOther(request.getAmbulanceTypeOther())
                .fleetCount(request.getFleetCount())
                .build();
    }

    public void updateEntity(
            AmbulanceFleetCount entity,
            AmbulanceFleetCountRequest request
    ) {
        if (entity == null || request == null) return;
        entity.setAmbulanceType(request.getAmbulanceType());
        entity.setAmbulanceTypeOther(request.getAmbulanceTypeOther());
        entity.setFleetCount(request.getFleetCount());
    }

    public AmbulanceFleetCountResponse toResponse(
            AmbulanceFleetCount entity
    ) {
        if (entity == null) return null;
        return AmbulanceFleetCountResponse.builder()
                .fleetCountId(entity.getFleetCountId())
                .organizationId(entity.getOrganizationId())
                .ambulanceType(entity.getAmbulanceType())
                .ambulanceTypeOther(entity.getAmbulanceTypeOther())
                .fleetCount(entity.getFleetCount())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }


    // ============================================================
    // AMBULANCES
    // ============================================================

    public Ambulance toEntity(
            AmbulanceRequest request,
            String organizationId
    ) {
        if (request == null) return null;
        return Ambulance.builder()
                .organizationId(organizationId)
                .registrationNumber(request.getRegistrationNumber())
                .ambulanceType(request.getAmbulanceType())
                .ambulanceTypeOther(request.getAmbulanceTypeOther())
                .modelMake(request.getModelMake())
                .yearOfManufacture(request.getYearOfManufacture())
                .insuranceValidUntil(request.getInsuranceValidUntil())
                .fitnessValidUntil(request.getFitnessValidUntil())
                .status(AmbulanceStatus.available)
                .build();
    }

    public void updateEntity(
            Ambulance entity,
            AmbulanceRequest request
    ) {
        if (entity == null || request == null) return;
        entity.setRegistrationNumber(request.getRegistrationNumber());
        entity.setAmbulanceType(request.getAmbulanceType());
        entity.setAmbulanceTypeOther(request.getAmbulanceTypeOther());
        entity.setModelMake(request.getModelMake());
        entity.setYearOfManufacture(request.getYearOfManufacture());
        entity.setInsuranceValidUntil(request.getInsuranceValidUntil());
        entity.setFitnessValidUntil(request.getFitnessValidUntil());
    }

    public AmbulanceResponse toResponse(
            Ambulance entity
    ) {
        if (entity == null) return null;
        return AmbulanceResponse.builder()
                .ambulanceId(entity.getAmbulanceId())
                .organizationId(entity.getOrganizationId())
                .registrationNumber(entity.getRegistrationNumber())
                .ambulanceType(entity.getAmbulanceType())
                .ambulanceTypeOther(entity.getAmbulanceTypeOther())
                .modelMake(entity.getModelMake())
                .yearOfManufacture(entity.getYearOfManufacture())
                .insuranceValidUntil(entity.getInsuranceValidUntil())
                .fitnessValidUntil(entity.getFitnessValidUntil())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    // ============================================================
    // AMBULANCE DOCUMENTS
    // ============================================================

    public AmbulanceDocumentResponse toResponse(
            AmbulanceDocument entity
    ) {
        if (entity == null) return null;
        return AmbulanceDocumentResponse.builder()
                .documentId(entity.getDocumentId())
                .ambulanceId(entity.getAmbulanceId())
                .documentType(entity.getDocumentType())
                .fileName(entity.getFileName())
                .documentUrl(entity.getCloudinaryUrl())
                .contentType(entity.getContentType())
                .fileSizeBytes(entity.getFileSizeBytes())
                .uploadedByDriverId(entity.getUploadedByDriverId())
                .verificationStatus(entity.getVerificationStatus())
                .rejectionReason(entity.getRejectionReason())
                .uploadedAt(entity.getUploadedAt())
                .verifiedAt(entity.getVerifiedAt())
                .build();
    }

    // ============================================================
    // AMBULANCE STATUS HISTORY
    // ============================================================

    public AmbulanceStatusHistoryResponse toResponse(
            AmbulanceStatusHistory entity
    ) {
        if (entity == null) return null;
        return AmbulanceStatusHistoryResponse.builder()
                .historyId(entity.getHistoryId())
                .ambulanceId(entity.getAmbulanceId())
                .oldStatus(entity.getOldStatus())
                .newStatus(entity.getNewStatus())
                .changedBy(entity.getChangedBy())
                .changedAt(entity.getChangedAt())
                .remarks(entity.getRemarks())
                .build();
    }

    // ============================================================
    // AMBULANCE SERVICE AREAS
    // ============================================================

    private final tools.jackson.databind.ObjectMapper objectMapper = new tools.jackson.databind.ObjectMapper();

    private String writeJson(List<String> list) {
        if (list == null) return null;
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize specificAreas list to JSON", e);
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> readJson(String json) {
        if (json == null) return null;
        try {
            return objectMapper.readValue(json, List.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize JSON to specificAreas list", e);
        }
    }

    public AmbulanceServiceArea toEntity(
            AmbulanceServiceAreaRequest request,
            String organizationId
    ) {
        if (request == null) return null;
        return AmbulanceServiceArea.builder()
                .organizationId(organizationId)
                .coverageType(request.getCoverageType())
                .specificAreas(writeJson(request.getSpecificAreas()))
                .build();
    }

    public void updateEntity(
            AmbulanceServiceArea entity,
            AmbulanceServiceAreaRequest request
    ) {
        if (entity == null || request == null) return;
        entity.setCoverageType(request.getCoverageType());
        entity.setSpecificAreas(writeJson(request.getSpecificAreas()));
    }

    public AmbulanceServiceAreaResponse toResponse(
            AmbulanceServiceArea entity
    ) {
        if (entity == null) return null;
        return AmbulanceServiceAreaResponse.builder()
                .serviceAreaId(entity.getServiceAreaId())
                .organizationId(entity.getOrganizationId())
                .coverageType(entity.getCoverageType())
                .specificAreas(readJson(entity.getSpecificAreas()))
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
