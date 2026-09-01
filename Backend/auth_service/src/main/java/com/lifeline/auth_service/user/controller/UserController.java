package com.lifeline.auth_service.user.controller;

import com.lifeline.auth_service.user.dto.UpdateAccountStatusRequest;
import com.lifeline.auth_service.user.dto.UpdateUserRequest;
import com.lifeline.auth_service.user.dto.UserResponse;
import com.lifeline.auth_service.user.service.UserService;
import com.lifeline.auth_service.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMe() {
        String identifier = com.lifeline.auth_service.security.SecurityUtils.getCurrentLoginIdentifier();
        return ResponseEntity.ok(userService.getByLoginIdentifier(identifier));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getById(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getById(userId));
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAll() {
        return ResponseEntity.ok(userService.getAll());
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UserResponse> update(@PathVariable Long userId, @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userService.update(userId, request));
    }

    @PatchMapping("/{userId}/status")
    public ResponseEntity<UserResponse> updateStatus(@PathVariable Long userId, @Valid @RequestBody UpdateAccountStatusRequest request) {
        return ResponseEntity.ok(userService.updateStatus(userId, request));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> delete(@PathVariable Long userId) {
        userService.delete(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/me/change-password")
    public ResponseEntity<java.util.Map<String, String>> changePassword(
            java.security.Principal principal,
            @Valid @RequestBody com.lifeline.auth_service.auth.dto.ChangePasswordRequest request
    ) {
        authService.changePassword(principal.getName(), request);
        return ResponseEntity.ok(java.util.Map.of("message", "Password changed successfully"));
    }
}
