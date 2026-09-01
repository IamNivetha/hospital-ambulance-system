package com.lifeline.lifeline_service.payment.dto;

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
public class SettlementPaymentResponse {
    private String settlementPaymentId;
    private String settlementId;
    private String paymentId;
    private BigDecimal amount;
    private LocalDateTime createdAt;
}
