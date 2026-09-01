package com.lifeline.auth_service.identity.dto;

import com.lifeline.auth_service.identity.entity.IdentityType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class IdentityVerificationRequest {
    @NotNull
    private Long userId;

    @NotNull
    private IdentityType identityType;

    @NotBlank
    private String identityNumber; // raw value - will be hashed, never stored in plain text
}
