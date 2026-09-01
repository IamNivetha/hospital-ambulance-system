package com.lifeline.lifeline_service.organization.dto;

import com.lifeline.lifeline_service.organization.enums.HospitalType;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.organization.enums.ProviderSubtype;
import com.lifeline.lifeline_service.organization.enums.RegistrationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationRegistrationResponse {
    private String registrationRequestId;
    private Long userId;
    private OrgType orgType;
    private ProviderSubtype providerSubtype;
    private String name;
    private String registrationNumber;
    private HospitalType hospitalType;
    private String hospitalSpecialization;
    private String primaryPhone;
    private String alternatePhone;
    private String emergencyHotline;
    private String email;
    private String website;
    private Short yearEstablished;
    private String contactPersonName;
    private String contactPersonDesignation;
    private String gstNumber;
    private String facebookUrl;
    private String twitterUrl;
    private String instagramUrl;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String pincode;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Boolean hasAmbulanceService;
    private Boolean ambulanceAvailableForLifeline;
    private String orgCode;
    private RegistrationStatus status;
    private String rejectionReason;
    private String approvedOrganizationId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceConfigResponse ambulanceServiceConfig;
    private java.util.List<com.lifeline.lifeline_service.ambulance.dto.AmbulancePaymentModeResponse> paymentModes;
    private java.util.List<com.lifeline.lifeline_service.ambulance.dto.AmbulanceFleetCountResponse> fleetCounts;
    private com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceAreaResponse serviceArea;

    // NGO specific pre-approval fields
    private String ngoLegalEntityType;
    private Boolean ngoHas12a;
    private String ngoSection12aNumber;
    private Boolean ngoHas80g;
    private String ngoSection80gNumber;
    private Boolean ngoHasFcra;
    private String ngoFcraNumber;
}
