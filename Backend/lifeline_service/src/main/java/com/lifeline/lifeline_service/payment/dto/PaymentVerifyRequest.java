package com.lifeline.lifeline_service.payment.dto;

import com.lifeline.lifeline_service.payment.enums.VerificationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentVerifyRequest {

    @NotNull(message = "Action is required")
    private VerificationStatus action;

    private String remarks;
}
