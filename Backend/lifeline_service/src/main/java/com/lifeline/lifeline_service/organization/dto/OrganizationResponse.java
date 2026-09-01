package com.lifeline.lifeline_service.organization.dto;

import com.lifeline.lifeline_service.organization.enums.HospitalType;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.organization.enums.OrgVerificationStatus;
import com.lifeline.lifeline_service.organization.enums.ProviderSubtype;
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
public class OrganizationResponse {
    private String organizationId;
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
    private OrgVerificationStatus verificationStatus;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean emailSent;
    private String emailError;
}
