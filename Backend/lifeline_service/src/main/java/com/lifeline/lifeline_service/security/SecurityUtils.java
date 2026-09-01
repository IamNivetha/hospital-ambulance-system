package com.lifeline.lifeline_service.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

public class SecurityUtils {

    private SecurityUtils() {
    }

    private static Jwt currentJwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        if (authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt;
        }
        return null;
    }

    /** auth_service_db.app_users.user_id — use this to populate *_id FKs like patients.user_id. */
    public static Long getCurrentUserId() {
        Jwt jwt = currentJwt();
        if (jwt == null) return null;
        Object userId = jwt.getClaim("userId");
        return userId == null ? null : Long.valueOf(userId.toString());
    }

    public static String getCurrentPublicId() {
        Jwt jwt = currentJwt();
        return jwt == null ? null : jwt.getClaimAsString("publicId");
    }

    public static String getCurrentUsername() {
        Jwt jwt = currentJwt();
        return jwt == null ? null : jwt.getSubject();
    }

    /** Single bundle of everything above, plus roles — use this in new controllers going forward. */
    public static AuthenticatedUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return new AuthenticatedUser(
                getCurrentUserId(),
                getCurrentPublicId(),
                getCurrentUsername(),
                roles
        );
    }
}
