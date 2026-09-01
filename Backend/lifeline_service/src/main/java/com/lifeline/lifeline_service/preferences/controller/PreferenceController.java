package com.lifeline.lifeline_service.preferences.controller;

import com.lifeline.lifeline_service.common.enums.AppRole;
import com.lifeline.lifeline_service.common.exception.AuthenticationRequiredException;
import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.preferences.dto.NotificationPreferenceRequest;
import com.lifeline.lifeline_service.preferences.dto.NotificationPreferenceResponse;
import com.lifeline.lifeline_service.preferences.dto.PrivacyPreferenceRequest;
import com.lifeline.lifeline_service.preferences.dto.PrivacyPreferenceResponse;
import com.lifeline.lifeline_service.preferences.service.NotificationPreferenceService;
import com.lifeline.lifeline_service.preferences.service.PrivacyPreferenceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * One controller for both preference types, shared by every role.
 *
 * "role" is an optional query param (?role=DRIVER etc.) for the rare case a
 * single account holds more than one role; it defaults to the first role on
 * the caller's access token. Whatever role is used, it must already be one of
 * the roles on the token - a driver token can never read/write another
 * role's preferences, even for the same user_id.
 */
@RestController
@RequestMapping("/api/preferences")
@RequiredArgsConstructor
public class PreferenceController {

    private final PrivacyPreferenceService privacyPreferenceService;
    private final NotificationPreferenceService notificationPreferenceService;

    @GetMapping("/privacy")
    public ResponseEntity<PrivacyPreferenceResponse> getPrivacy(@RequestParam(required = false) String role) {
        Long userId = SecurityUtils.currentUserId();
        return ResponseEntity.ok(privacyPreferenceService.getOrCreateDefaults(userId, resolveRole(role)));
    }

    @PutMapping("/privacy")
    public ResponseEntity<PrivacyPreferenceResponse> updatePrivacy(@RequestParam(required = false) String role,
                                                                     @Valid @RequestBody PrivacyPreferenceRequest request) {
        Long userId = SecurityUtils.currentUserId();
        return ResponseEntity.ok(privacyPreferenceService.update(userId, resolveRole(role), request));
    }

    @GetMapping("/notifications")
    public ResponseEntity<NotificationPreferenceResponse> getNotifications(@RequestParam(required = false) String role) {
        Long userId = SecurityUtils.currentUserId();
        return ResponseEntity.ok(notificationPreferenceService.getOrCreateDefaults(userId, resolveRole(role)));
    }

    @PutMapping("/notifications")
    public ResponseEntity<NotificationPreferenceResponse> updateNotifications(
            @RequestParam(required = false) String role,
            @Valid @RequestBody NotificationPreferenceRequest request) {
        Long userId = SecurityUtils.currentUserId();
        return ResponseEntity.ok(notificationPreferenceService.update(userId, resolveRole(role), request));
    }

    private AppRole resolveRole(String roleParam) {
        List<String> jwtRoles = SecurityUtils.currentRoles();

        String raw = (roleParam != null && !roleParam.isBlank())
                ? roleParam.toUpperCase()
                : jwtRoles.stream().findFirst().map(String::toUpperCase).orElse(null);

        if (raw == null) {
            throw new AuthenticationRequiredException("Access token has no role claim");
        }
        // Defensive: tolerate a "ROLE_" prefix in case an older token was minted
        // before auth_service's JwtService stopped embedding Spring Security's
        // internal authority prefix into the roles claim.
        final String candidate = raw.startsWith("ROLE_") ? raw.substring(5) : raw;

        if (jwtRoles.stream().noneMatch(r -> stripRolePrefix(r).equalsIgnoreCase(candidate))) {
            throw new AuthenticationRequiredException("Requested role '" + candidate + "' is not one of the roles on this token");
        }
        try {
            return AppRole.valueOf(candidate);
        } catch (IllegalArgumentException ex) {
            throw new ResourceNotFoundException(
                    "Role '" + candidate + "' has no matching value in privacy_preferences/notification_preferences.role - "
                    + "see the mismatch noted in AppRole.java (auth_service_db.roles vs lifeline_db preferences ENUM)");
        }
    }

    private String stripRolePrefix(String role) {
        return role.startsWith("ROLE_") ? role.substring(5) : role;
    }
}
