package com.lifeline.auth_service.login_attempt.controller;

import com.lifeline.auth_service.login_attempt.entity.LoginAttempt;
import com.lifeline.auth_service.login_attempt.repository.LoginAttemptRepository;
import com.lifeline.auth_service.login_attempt.service.LoginAttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Read-only endpoints for inspecting login attempts - useful for testing
 * and admin dashboards. There is intentionally no POST/PUT/DELETE here:
 * rows are only ever written internally by AuthService via LoginAttemptService.
 *
 * Not listed in SecurityConfig's PUBLIC_ENDPOINTS, so a valid JWT is required.
 */
@RestController
@RequestMapping("/api/login-attempts")
@RequiredArgsConstructor
public class LoginAttemptController {

    private final LoginAttemptRepository loginAttemptRepository;
    private final LoginAttemptService loginAttemptService;

    @GetMapping("/{identifier}")
    public ResponseEntity<List<LoginAttempt>> getAttempts(@PathVariable String identifier) {
        return ResponseEntity.ok(loginAttemptRepository.findByIdentifierOrderByCreatedAtDesc(identifier));
    }

    @GetMapping("/{identifier}/locked")
    public ResponseEntity<Map<String, Boolean>> isLocked(@PathVariable String identifier) {
        return ResponseEntity.ok(Map.of("locked", loginAttemptService.isTemporarilyLocked(identifier)));
    }
}
