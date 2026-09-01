package com.lifeline.lifeline_service.ambulance.dto;

import com.lifeline.lifeline_service.ambulance.enums.PaymentMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmbulancePaymentModeResponse {

    private Long paymentModeId;
    private String organizationId;
    private PaymentMode paymentMode;
    private String otherPaymentMode;
    private Boolean isEnabled;
    private LocalDateTime createdAt;
}
