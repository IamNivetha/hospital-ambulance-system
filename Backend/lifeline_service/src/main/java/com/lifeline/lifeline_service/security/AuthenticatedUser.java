package com.lifeline.lifeline_service.security;

import java.util.List;

/**
 * A single, convenient bundle of what any controller needs to know about
 * the calling user — built from the verified Jwt's claims (never from a
 * DB lookup; see CustomUserDetailsService's note on why). SecurityUtils
 * builds and hands these out.
 */
public record AuthenticatedUser(
        Long userId,
        String publicId,
        String username,
        List<String> roles
) {

    public boolean hasRole(Role role) {
        return roles != null && roles.stream()
                .anyMatch(r -> {
                    String normalized = r.startsWith("ROLE_") ? r.substring(5) : r;
                    return normalized.equalsIgnoreCase(role.name());
                });
    }
}
