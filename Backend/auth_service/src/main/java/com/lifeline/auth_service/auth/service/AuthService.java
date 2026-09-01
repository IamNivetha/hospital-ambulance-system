package com.lifeline.auth_service.auth.service;

import com.lifeline.auth_service.auth.dto.*;
import com.lifeline.auth_service.exception.AuthenticationException;
import com.lifeline.auth_service.exception.DuplicateResourceException;
import com.lifeline.auth_service.exception.ResourceNotFoundException;
import com.lifeline.auth_service.login_attempt.service.LoginAttemptService;
import com.lifeline.auth_service.refresh_token.entity.RefreshToken;
import com.lifeline.auth_service.refresh_token.service.RefreshTokenService;
import com.lifeline.auth_service.role.entity.Role;
import com.lifeline.auth_service.role.repository.RoleRepository;
import com.lifeline.auth_service.security.JwtService;
import com.lifeline.auth_service.session.entity.LogoutReason;
import com.lifeline.auth_service.session.service.SessionService;
import com.lifeline.auth_service.user.entity.AccountStatus;
import com.lifeline.auth_service.user.entity.AppUser;
import com.lifeline.auth_service.user.repository.AppUserRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final SessionService sessionService;
    private final LoginAttemptService loginAttemptService;
    private final com.lifeline.auth_service.security.CustomUserDetailsService userDetailsService;

    public AuthResponse register(RegisterRequest request, HttpServletRequest httpRequest) {
        if (appUserRepository.existsByLoginIdentifier(request.getLoginIdentifier())) {
            throw new DuplicateResourceException("Login identifier already in use");
        }
        if (request.getPhone() != null && appUserRepository.existsByPhone(request.getPhone())) {
            throw new DuplicateResourceException("Phone already in use");
        }
        if (request.getEmail() != null && appUserRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already in use");
        }

        String roleName = (request.getRole() == null || request.getRole().isBlank())
                ? "PATIENT" : request.getRole().toUpperCase();

        Role role = roleRepository.findByRoleName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        Set<Role> roles = new HashSet<>();
        roles.add(role);

        AppUser user = AppUser.builder()
                .loginIdentifier(request.getLoginIdentifier())
                .phone(request.getPhone())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .accountStatus(AccountStatus.ACTIVE)
                .roles(roles)
                .build();

        AppUser saved = appUserRepository.save(user);

        return issueTokens(saved, "Registration Device", "web", null, null, httpRequest);
    }

    public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        String identifier = request.getLoginIdentifier();
        String ipAddress = httpRequest != null ? httpRequest.getRemoteAddr() : null;

        if (loginAttemptService.isTemporarilyLocked(identifier)) {
            loginAttemptService.recordLocked(identifier, ipAddress, "Too many failed attempts");
            throw new AuthenticationException("Account temporarily locked due to too many failed login attempts");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(identifier, request.getPassword())
            );
        } catch (BadCredentialsException ex) {
            loginAttemptService.recordFailure(identifier, ipAddress, "Invalid credentials");
            throw new AuthenticationException("Invalid login identifier or password");
        }

        AppUser user = appUserRepository.findByLoginIdentifier(identifier)
                .orElseThrow(() -> new AuthenticationException("Invalid login identifier or password"));

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            loginAttemptService.recordFailure(identifier, ipAddress, "Account " + user.getAccountStatus().name().toLowerCase());
            throw new AuthenticationException("Account is " + user.getAccountStatus().name().toLowerCase());
        }

        loginAttemptService.recordSuccess(identifier, ipAddress);

        return issueTokens(user, request.getDeviceName(), request.getDeviceType(),
                request.getOperatingSystem(), request.getBrowser(), httpRequest);
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken token = refreshTokenService.validateAndGet(request.getRefreshToken());

        AppUser user = appUserRepository.findById(token.getUserId())
                .orElseThrow(() -> new AuthenticationException("User no longer exists"));

        // rotate: revoke old, issue new
        refreshTokenService.revoke(token.getTokenId());

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getLoginIdentifier());
        String accessToken = jwtService.generateAccessToken(userDetails, user.getUserId(), user.getPublicId());
        String newRefreshToken = refreshTokenService.issueToken(user.getUserId(), token.getDeviceName(), token.getIpAddress());

        return AuthResponse.builder()
                .userId(user.getUserId())
                .publicId(user.getPublicId())
                .loginIdentifier(user.getLoginIdentifier())
                .roles(user.getRoles().stream().map(Role::getRoleName).collect(Collectors.toSet()))
                .accessToken(accessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .build();
    }

    public void logout(LogoutRequest request) {
        RefreshToken token = refreshTokenService.validateAndGet(request.getRefreshToken());
        refreshTokenService.revoke(token.getTokenId());
    }

    public void changePassword(String loginIdentifier, ChangePasswordRequest request) {
        AppUser user = appUserRepository.findByLoginIdentifier(loginIdentifier)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + loginIdentifier));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new AuthenticationException("Old password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        appUserRepository.save(user);
        refreshTokenService.revokeAllForUser(user.getUserId());
    }

    public void resetPassword(String loginIdentifier, String newPassword) {
        AppUser user = appUserRepository.findByLoginIdentifier(loginIdentifier)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + loginIdentifier));
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        appUserRepository.save(user);
        refreshTokenService.revokeAllForUser(user.getUserId());
    }

    private AuthResponse issueTokens(AppUser user, String deviceName, String deviceType,
                                      String os, String browser, HttpServletRequest httpRequest) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getLoginIdentifier());
        String accessToken = jwtService.generateAccessToken(userDetails, user.getUserId(), user.getPublicId());

        String ipAddress = httpRequest != null ? httpRequest.getRemoteAddr() : null;
        String refreshToken = refreshTokenService.issueToken(user.getUserId(), deviceName, ipAddress);

        sessionService.startSession(user.getUserId(), deviceType, deviceName, os, browser, ipAddress, null);

        return AuthResponse.builder()
                .userId(user.getUserId())
                .publicId(user.getPublicId())
                .loginIdentifier(user.getLoginIdentifier())
                .roles(user.getRoles().stream().map(Role::getRoleName).collect(Collectors.toSet()))
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .build();
    }
}
