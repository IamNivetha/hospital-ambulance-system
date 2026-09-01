package com.lifeline.auth_service.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long userId;
    private String publicId;
    private String loginIdentifier;
    private String phone;
    private String email;
    private String accountStatus;
    private Set<String> roles;
    private LocalDateTime createdAt;
}
