package com.lifeline.lifeline_service.payment.entity;

import com.lifeline.lifeline_service.payment.enums.*;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @Column(name = "payment_id", columnDefinition = "CHAR(36)", updatable = false)
    private String paymentId;

    @Column(name = "trip_id", nullable = false, columnDefinition = "CHAR(36)")
    private String tripId;

    @Enumerated(EnumType.STRING)
    @Column(name = "payer_type", nullable = false)
    private PayerType payerType;

    @Column(name = "payer_id", length = 36)
    private String payerId;

    @Column(name = "payer_name", length = 150)
    private String payerName;

    @Column(name = "payer_phone", length = 20)
    private String payerPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "collector_type", nullable = false)
    private CollectorType collectorType;

    @Column(name = "collector_id", length = 36)
    private String collectorId;

    @Column(name = "collected_by_driver_id", columnDefinition = "CHAR(36)")
    private String collectedByDriverId;

    @Column(name = "collected_by_organization_id", columnDefinition = "CHAR(36)")
    private String collectedByOrganizationId;

    @Column(name = "organization_id", columnDefinition = "CHAR(36)")
    private String organizationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_purpose", nullable = false)
    private PaymentPurpose paymentPurpose;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Column(name = "payment_gateway", nullable = false, length = 50)
    @Builder.Default
    private String paymentGateway = "RAZORPAY";

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    @Builder.Default
    private String currency = "INR";

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    private VerificationStatus verificationStatus;

    @Column(name = "verified_by")
    private Long verifiedBy;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "verification_remarks", length = 500)
    private String verificationRemarks;

    @Column(name = "razorpay_order_id", length = 100)
    private String razorpayOrderId;

    @Column(name = "razorpay_payment_id", length = 100)
    private String razorpayPaymentId;

    @Column(name = "razorpay_signature", length = 255)
    private String razorpaySignature;

    @Column(name = "razorpay_refund_id", length = 100)
    private String razorpayRefundId;

    @Enumerated(EnumType.STRING)
    @Column(name = "refund_status", nullable = false)
    private RefundStatus refundStatus;

    @Column(name = "refund_attempts", nullable = false)
    private byte refundAttempts;

    @Column(name = "qr_reference", length = 100)
    private String qrReference;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void ensureId() {
        if (paymentId == null) {
            paymentId = UUID.randomUUID().toString();
        }
        if (paymentStatus == null) {
            paymentStatus = PaymentStatus.PENDING;
        }
        if (verificationStatus == null) {
            verificationStatus = VerificationStatus.PENDING;
        }
        if (refundStatus == null) {
            refundStatus = RefundStatus.NOT_APPLICABLE;
        }
    }
}
