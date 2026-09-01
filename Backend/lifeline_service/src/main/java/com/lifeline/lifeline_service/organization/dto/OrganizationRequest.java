package com.lifeline.lifeline_service.organization.dto;

import com.lifeline.lifeline_service.organization.enums.HospitalType;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.organization.enums.ProviderSubtype;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrganizationRequest {

    @NotNull
    private OrgType orgType;

    // Required when orgType = ambulance_provider, must be null when orgType = hospital - validated in OrganizationService.
    private ProviderSubtype providerSubtype;

    @NotBlank
    private String name;

    private String registrationNumber;

    // Required when orgType = hospital, must be null when orgType = ambulance_provider - validated in OrganizationService.
    private HospitalType hospitalType;

    private String hospitalSpecialization;

    @NotBlank
    private String primaryPhone;

    private String alternatePhone;
    private String emergencyHotline;

    @NotBlank
    @Email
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

    @NotNull
    @DecimalMin(value = "-90.0")
    @DecimalMax(value = "90.0")
    private BigDecimal latitude;

    @NotNull
    @DecimalMin(value = "-180.0")
    @DecimalMax(value = "180.0")
    private BigDecimal longitude;

    private Boolean hasAmbulanceService;
    private Boolean ambulanceAvailableForLifeline;

    private com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceConfigRequest ambulanceServiceConfig;
    private java.util.List<com.lifeline.lifeline_service.ambulance.dto.AmbulancePaymentModeRequest> paymentModes;
    private java.util.List<com.lifeline.lifeline_service.ambulance.dto.AmbulanceFleetCountRequest> fleetCounts;
    private com.lifeline.lifeline_service.ambulance.dto.AmbulanceServiceAreaRequest serviceArea;

    // NGO specific pre-approval fields
    private String ngoLegalEntityType;
    private Boolean ngoHas12a;
    private String ngoSection12aNumber;
    private Boolean ngoHas80g;
    private String ngoSection80gNumber;
    private Boolean ngoHasFcra;
    private String ngoFcraNumber;
}
