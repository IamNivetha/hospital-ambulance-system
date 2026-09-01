package com.lifeline.auth_service.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private Long userId;
    private String publicId;
    private String loginIdentifier;
    private Set<String> roles;
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long expiresInMs;
}
