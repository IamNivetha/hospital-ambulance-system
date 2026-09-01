package com.lifeline.lifeline_service.organization.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "organization_registration_ambulance_service_config")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationRegistrationAmbulanceServiceConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "service_config_id", updatable = false)
    private Long serviceConfigId;

    @Column(
            name = "registration_request_id",
            nullable = false,
            columnDefinition = "CHAR(36)",
            unique = true,
            updatable = false
    )
    private String registrationRequestId;

    @Column(name = "provides_ambulance_service", nullable = false)
    @Builder.Default
    private Boolean providesAmbulanceService = false;

    @Column(name = "service_24x7", nullable = false)
    @Builder.Default
    private Boolean service24x7 = false;

    @Column(name = "operating_from")
    private LocalTime operatingFrom;

    @Column(name = "operating_to")
    private LocalTime operatingTo;

    @Column(name = "service_radius_km", precision = 8, scale = 2)
    private BigDecimal serviceRadiusKm;

    @Column(name = "average_response_time_minutes")
    private Integer averageResponseTimeMinutes;

    @Column(name = "base_fare", precision = 10, scale = 2)
    private BigDecimal baseFare;

    @Column(name = "per_km_charge", precision = 10, scale = 2)
    private BigDecimal perKmCharge;

    @Column(name = "waiting_charge", precision = 10, scale = 2)
    private BigDecimal waitingCharge;

    @Column(name = "oxygen_equipment_charge", precision = 10, scale = 2)
    private BigDecimal oxygenEquipmentCharge;

    @Column(name = "ventilator_equipment_charge", precision = 10, scale = 2)
    private BigDecimal ventilatorEquipmentCharge;

    @Column(name = "other_equipment_charge", precision = 10, scale = 2)
    private BigDecimal otherEquipmentCharge;

    @Column(name = "ambulance_emergency_helpline", length = 30)
    private String ambulanceEmergencyHelpline;

    @Column(name = "financial_aid_available", nullable = false)
    @Builder.Default
    private Boolean financialAidAvailable = false;

    @Column(name = "financial_aid_max_amount", precision = 12, scale = 2)
    private BigDecimal financialAidMaxAmount;

    @Column(name = "food_accommodation_support", nullable = false)
    @Builder.Default
    private Boolean foodAccommodationSupport = false;

    @Column(name = "volunteer_support", nullable = false)
    @Builder.Default
    private Boolean volunteerSupport = false;

    @Column(name = "medical_counseling", nullable = false)
    @Builder.Default
    private Boolean medicalCounseling = false;

    @Column(name = "blood_donor_coordination", nullable = false)
    @Builder.Default
    private Boolean bloodDonorCoordination = false;

    @Column(name = "bed_coordination", nullable = false)
    @Builder.Default
    private Boolean bedCoordination = false;

    @Column(name = "eligibility_criteria", columnDefinition = "TEXT")
    private String eligibilityCriteria;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
