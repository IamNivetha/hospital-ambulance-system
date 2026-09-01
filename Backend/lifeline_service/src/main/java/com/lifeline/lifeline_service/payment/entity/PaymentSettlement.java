package com.lifeline.lifeline_service.payment.entity;

import com.lifeline.lifeline_service.payment.enums.SettlementStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payment_settlements")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentSettlement {

    @Id
    @Column(name = "settlement_id", columnDefinition = "CHAR(36)", updatable = false)
    private String settlementId;

    @Column(name = "settlement_reference", nullable = false, unique = true, length = 50)
    private String settlementReference;

    @Column(name = "organization_id", nullable = false, columnDefinition = "CHAR(36)")
    private String organizationId;

    @Column(name = "payment_count", nullable = false)
    private int paymentCount;

    @Column(name = "gross_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal grossAmount;

    @Column(name = "platform_fee", nullable = false, precision = 12, scale = 2)
    private BigDecimal platformFee;

    @Column(name = "settlement_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal settlementAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "settlement_status", nullable = false)
    private SettlementStatus settlementStatus;

    @Column(name = "verified_by")
    private Long verifiedBy;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "processing_at")
    private LocalDateTime processingAt;

    @Column(name = "razorpay_transfer_id", length = 100)
    private String razorpayTransferId;

    @Column(name = "settled_at")
    private LocalDateTime settledAt;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "settlement_period_start")
    private LocalDateTime settlementPeriodStart;

    @Column(name = "settlement_period_end")
    private LocalDateTime settlementPeriodEnd;

    @PrePersist
    public void ensureId() {
        if (settlementId == null) {
            settlementId = UUID.randomUUID().toString();
        }
        if (settlementStatus == null) {
            settlementStatus = SettlementStatus.PENDING;
        }
        if (platformFee == null) {
            platformFee = BigDecimal.ZERO;
        }
    }
}
