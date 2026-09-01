package com.lifeline.lifeline_service.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "settlement_payments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettlementPayment {

    @Id
    @Column(name = "settlement_payment_id", columnDefinition = "CHAR(36)", updatable = false)
    private String settlementPaymentId;

    @Column(name = "settlement_id", nullable = false, columnDefinition = "CHAR(36)")
    private String settlementId;

    @Column(name = "payment_id", nullable = false, columnDefinition = "CHAR(36)")
    private String paymentId;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void ensureId() {
        if (settlementPaymentId == null) {
            settlementPaymentId = UUID.randomUUID().toString();
        }
    }
}
