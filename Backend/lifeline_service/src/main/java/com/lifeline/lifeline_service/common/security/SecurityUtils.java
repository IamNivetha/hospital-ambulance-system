package com.lifeline.lifeline_service.common.security;

import com.lifeline.lifeline_service.common.exception.AuthenticationRequiredException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

/**
 * lifeline_service never issues tokens - it only validates the access token
 * that auth_service minted (see auth_service's JwtService#generateAccessToken,
 * claims: userId, publicId, roles, type). This reads those same claims back
 * out of the Jwt principal Spring Security's resource-server support puts in
 * the SecurityContext.
 */
public final class SecurityUtils {

    private SecurityUtils() {}

    public static Jwt currentJwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new AuthenticationRequiredException("No authenticated user in security context");
        }
        return jwt;
    }

    public static Long currentUserId() {
        Object userId = currentJwt().getClaim("userId");
        if (userId == null) {
            throw new AuthenticationRequiredException("Access token does not contain a userId claim");
        }
        return Long.valueOf(userId.toString());
    }

    public static String currentPublicId() {
        return currentJwt().getClaimAsString("publicId");
    }

    public static List<String> currentRoles() {
        List<String> roles = currentJwt().getClaimAsStringList("roles");
        return roles == null ? List.of() : roles;
    }

    public static boolean hasRole(String role) {
        return currentRoles().stream().anyMatch(r -> r.equalsIgnoreCase(role));
    }
}
