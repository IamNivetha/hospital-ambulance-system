package com.lifeline.lifeline_service.payment.dto;

import com.lifeline.lifeline_service.payment.enums.PaymentMethod;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkPaymentRequest {

    @NotEmpty(message = "Trip IDs cannot be empty")
    private List<String> tripIds;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;
}
