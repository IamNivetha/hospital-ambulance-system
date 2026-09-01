package com.lifeline.lifeline_service.organization.entity;

import com.lifeline.lifeline_service.organization.enums.HospitalType;
import com.lifeline.lifeline_service.organization.enums.HospitalTypeConverter;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.organization.enums.OrgVerificationStatus;
import com.lifeline.lifeline_service.organization.enums.ProviderSubtype;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * NOTE: organizations.geo_point (POINT GENERATED ALWAYS AS ... STORED) is
 * deliberately NOT mapped here. MySQL computes it automatically from
 * latitude/longitude on every insert/update - mapping it as a normal JPA
 * column would make Hibernate try to write to a generated column, which
 * MySQL rejects. Leave it alone; nearby-search queries against it (later)
 * should use a native/JPQL query, not entity field access.
 */
@Entity
@Table(name = "organizations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Organization {

    @Id
    @Column(name = "organization_id", columnDefinition = "CHAR(36)", updatable = false)
    private String organizationId;

    // Cross-service reference: auth_service_db.app_users.user_id - intentionally no FK.
    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "org_type", nullable = false)
    private OrgType orgType;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider_subtype")
    private ProviderSubtype providerSubtype;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "registration_number", length = 100)
    private String registrationNumber;

    @Convert(converter = HospitalTypeConverter.class)
    @Column(name = "hospital_type")
    private HospitalType hospitalType;

    @Column(name = "hospital_specialization", length = 50)
    private String hospitalSpecialization;

    @Column(name = "primary_phone", nullable = false, length = 20)
    private String primaryPhone;

    @Column(name = "alternate_phone", length = 20)
    private String alternatePhone;

    @Column(name = "emergency_hotline", length = 20)
    private String emergencyHotline;

    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Column(name = "website", length = 200)
    private String website;

    @Column(name = "year_established")
    private Short yearEstablished;

    @Column(name = "contact_person_name", length = 150)
    private String contactPersonName;

    @Column(name = "contact_person_designation", length = 150)
    private String contactPersonDesignation;

    @Column(name = "gst_number", length = 50)
    private String gstNumber;

    @Column(name = "facebook_url", length = 500)
    private String facebookUrl;

    @Column(name = "twitter_url", length = 500)
    private String twitterUrl;

    @Column(name = "instagram_url", length = 500)
    private String instagramUrl;

    @Column(name = "address_line1", length = 200)
    private String addressLine1;

    @Column(name = "address_line2", length = 200)
    private String addressLine2;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "state", length = 100)
    private String state;

    @Column(name = "pincode", length = 10)
    private String pincode;

    @Column(name = "latitude", nullable = false, precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 9, scale = 6)
    private BigDecimal longitude;

    @Column(name = "has_ambulance_service", nullable = false)
    @Builder.Default
    private Boolean hasAmbulanceService = false;

    @Column(name = "ambulance_available_for_lifeline", nullable = false)
    @Builder.Default
    private Boolean ambulanceAvailableForLifeline = false;

    @Column(name = "org_code", length = 20)
    private String orgCode;

    @Column(name = "ambulance_provider_type", length = 50)
    private String ambulanceProviderType;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    @Builder.Default
    private OrgVerificationStatus verificationStatus = OrgVerificationStatus.pending;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void ensureId() {
        if (organizationId == null) {
            organizationId = UUID.randomUUID().toString();
        }
    }
}
