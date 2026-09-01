package com.lifeline.auth_service.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank
    private String loginIdentifier;

    @NotBlank
    private String password;

    private String deviceName;
    private String deviceType;
    private String operatingSystem;
    private String browser;
}
