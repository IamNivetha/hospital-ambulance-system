package com.lifeline.lifeline_service.ambulance.dto;

import com.lifeline.lifeline_service.ambulance.enums.PaymentMode;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AmbulancePaymentModeRequest {

    @NotNull(message = "Payment mode is required")
    private PaymentMode paymentMode;

    @Size(max = 100, message = "Other payment mode details must not exceed 100 characters")
    private String otherPaymentMode;

    @NotNull(message = "isEnabled is required")
    private Boolean isEnabled;
}
