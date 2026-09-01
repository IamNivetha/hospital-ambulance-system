package com.lifeline.auth_service.otp.dto;

import com.lifeline.auth_service.otp.entity.OtpPurpose;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VerifyOtpRequest {
    @NotBlank
    private String identifier;

    @NotNull
    private OtpPurpose purpose;

    @NotBlank
    private String otp;
}
