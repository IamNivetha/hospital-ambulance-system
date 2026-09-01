package com.lifeline.auth_service.user.service;

import com.lifeline.auth_service.exception.ResourceNotFoundException;
import com.lifeline.auth_service.user.dto.UpdateAccountStatusRequest;
import com.lifeline.auth_service.user.dto.UpdateUserRequest;
import com.lifeline.auth_service.user.dto.UserResponse;
import com.lifeline.auth_service.user.entity.AppUser;
import com.lifeline.auth_service.user.mapper.UserMapper;
import com.lifeline.auth_service.user.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final AppUserRepository appUserRepository;
    private final UserMapper userMapper;

    public UserResponse getById(Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        return userMapper.toResponse(user);
    }

    public UserResponse getByLoginIdentifier(String identifier) {
        AppUser user = appUserRepository.findByLoginIdentifier(identifier)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + identifier));
        return userMapper.toResponse(user);
    }

    public List<UserResponse> getAll() {
        return appUserRepository.findAll().stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    public UserResponse update(Long userId, UpdateUserRequest request) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        if (request.getEmail() != null) user.setEmail(request.getEmail());
        if (request.getPhone() != null) user.setPhone(request.getPhone());

        return userMapper.toResponse(appUserRepository.save(user));
    }

    public UserResponse updateStatus(Long userId, UpdateAccountStatusRequest request) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        user.setAccountStatus(request.getAccountStatus());
        return userMapper.toResponse(appUserRepository.save(user));
    }

    public void delete(Long userId) {
        if (!appUserRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found: " + userId);
        }
        appUserRepository.deleteById(userId);
    }
}
