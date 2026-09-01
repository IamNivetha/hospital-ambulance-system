package com.lifeline.auth_service.user.mapper;

import com.lifeline.auth_service.role.entity.Role;
import com.lifeline.auth_service.user.dto.UserResponse;
import com.lifeline.auth_service.user.entity.AppUser;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class UserMapper {
    public UserResponse toResponse(AppUser user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .publicId(user.getPublicId())
                .loginIdentifier(user.getLoginIdentifier())
                .phone(user.getPhone())
                .email(user.getEmail())
                .accountStatus(user.getAccountStatus().name())
                .roles(user.getRoles().stream().map(Role::getRoleName).collect(Collectors.toSet()))
                .createdAt(user.getCreatedAt())
                .build();
    }
}
