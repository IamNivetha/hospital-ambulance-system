package com.lifeline.lifeline_service.organization.entity;

import com.lifeline.lifeline_service.ambulance.enums.PaymentMode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "organization_registration_payment_modes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationRegistrationPaymentMode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_mode_id", updatable = false)
    private Long paymentModeId;

    @Column(
            name = "registration_request_id",
            nullable = false,
            columnDefinition = "CHAR(36)",
            updatable = false
    )
    private String registrationRequestId;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_mode", nullable = false)
    private PaymentMode paymentMode;

    @Column(name = "other_payment_mode", length = 100)
    private String otherPaymentMode;

    @Column(name = "is_enabled", nullable = false)
    @Builder.Default
    private Boolean isEnabled = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
