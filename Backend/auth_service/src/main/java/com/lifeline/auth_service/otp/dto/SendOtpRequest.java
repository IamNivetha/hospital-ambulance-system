package com.lifeline.auth_service.otp.dto;

import com.lifeline.auth_service.otp.entity.IdentifierType;
import com.lifeline.auth_service.otp.entity.OtpPurpose;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SendOtpRequest {
    @NotBlank
    private String identifier;

    private IdentifierType identifierType;

    @NotNull
    private OtpPurpose purpose;
}
