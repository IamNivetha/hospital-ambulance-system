package com.lifeline.auth_service.consent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConsentRequest {
    @NotNull
    private Long userId;

    @NotBlank
    private String termsVersion;

    @NotBlank
    private String privacyVersion;

    private String deviceInfo;
}
