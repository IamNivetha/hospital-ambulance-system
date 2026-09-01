package com.lifeline.lifeline_service.payment.entity;

import com.lifeline.lifeline_service.payment.enums.VerificationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payment_verification_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentVerificationHistory {

    @Id
    @Column(name = "verification_id", columnDefinition = "CHAR(36)", updatable = false)
    private String verificationId;

    @Column(name = "payment_id", nullable = false, columnDefinition = "CHAR(36)")
    private String paymentId;

    @Column(name = "verified_by", nullable = false)
    private Long verifiedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false)
    private VerificationStatus action;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @CreationTimestamp
    @Column(name = "verified_at", updatable = false)
    private LocalDateTime verifiedAt;

    @PrePersist
    public void ensureId() {
        if (verificationId == null) {
            verificationId = UUID.randomUUID().toString();
        }
    }
}
