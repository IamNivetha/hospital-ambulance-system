package com.lifeline.lifeline_service.payment.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkPaymentResponse {
    private String razorpayOrderId;
    private BigDecimal totalAmount;
    private List<String> tripIds;
    private List<String> paymentIds;
}
