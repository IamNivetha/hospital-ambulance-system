package com.lifeline.auth_service.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank
    private String loginIdentifier;

    private String phone;
    private String email;

    @NotBlank
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    private String password;

    /** e.g. PATIENT, DRIVER. Defaults to PATIENT if not supplied. */
    private String role;
}
