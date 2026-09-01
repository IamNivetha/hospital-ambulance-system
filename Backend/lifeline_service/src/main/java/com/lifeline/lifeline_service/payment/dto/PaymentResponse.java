package com.lifeline.lifeline_service.payment.dto;

import com.lifeline.lifeline_service.payment.enums.*;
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
public class PaymentResponse {
    private String paymentId;
    private String tripId;
    private PayerType payerType;
    private String payerId;
    private String payerName;
    private String payerPhone;
    private CollectorType collectorType;
    private String collectorId;
    private String collectedByDriverId;
    private String collectedByOrganizationId;
    private String organizationId;
    private PaymentPurpose paymentPurpose;
    private PaymentMethod paymentMethod;
    private String paymentGateway;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus paymentStatus;
    private VerificationStatus verificationStatus;
    private Long verifiedBy;
    private LocalDateTime verifiedAt;
    private String verificationRemarks;
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String razorpayRefundId;
    private RefundStatus refundStatus;
    private byte refundAttempts;
    private String qrReference;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
}
