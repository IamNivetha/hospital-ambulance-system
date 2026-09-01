package com.lifeline.lifeline_service.payment.dto;

import com.lifeline.lifeline_service.payment.enums.CollectorType;
import com.lifeline.lifeline_service.payment.enums.PayerType;
import com.lifeline.lifeline_service.payment.enums.PaymentMethod;
import com.lifeline.lifeline_service.payment.enums.PaymentPurpose;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    @NotBlank(message = "Trip ID is required")
    private String tripId;

    @NotNull(message = "Payer type is required")
    private PayerType payerType;

    private String payerId;
    private String payerName;
    private String payerPhone;

    @NotNull(message = "Collector type is required")
    private CollectorType collectorType;

    private String collectorId;

    @NotNull(message = "Payment purpose is required")
    private PaymentPurpose paymentPurpose;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;
}
