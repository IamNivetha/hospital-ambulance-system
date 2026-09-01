package com.lifeline.lifeline_service.payment.dto;

import com.lifeline.lifeline_service.payment.enums.SettlementStatus;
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
public class SettlementResponse {
    private String settlementId;
    private String settlementReference;
    private String organizationId;
    private int paymentCount;
    private BigDecimal grossAmount;
    private BigDecimal platformFee;
    private BigDecimal settlementAmount;
    private SettlementStatus settlementStatus;
    private Long verifiedBy;
    private LocalDateTime verifiedAt;
    private LocalDateTime processingAt;
    private String razorpayTransferId;
    private LocalDateTime settledAt;
    private String failureReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime settlementPeriodStart;
    private LocalDateTime settlementPeriodEnd;
}
