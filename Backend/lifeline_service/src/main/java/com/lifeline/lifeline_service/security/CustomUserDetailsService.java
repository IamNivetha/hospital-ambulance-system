package com.lifeline.lifeline_service.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * NOTE — this does NOT implement Spring Security's UserDetailsService the
 * way auth_service's version does. That one queries app_users by username
 * because auth_service is the one doing username/password login.
 *
 * lifeline_db has no credentials table (by design — see the schema's own
 * comment: "user_id fields referencing auth_service_db intentionally have
 * no FK"), and this service must not reach into auth_service_db either.
 * The token IS the identity here: auth_service already put userId,
 * publicId and roles on it and signed it.
 *
 * So this class's job is just to turn the "roles" claim into
 * GrantedAuthority objects, wired into Spring's JwtAuthenticationConverter
 * (used by SecurityConfig). That's the equivalent step to what
 * UserDetailsService does in auth_service — assigning authorities to the
 * authenticated identity — just sourced from the token instead of a DB row.
 */
@Service
public class CustomUserDetailsService {

    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(this::extractAuthorities);
        return converter;
    }

    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        List<String> roles = jwt.getClaimAsStringList("roles");

        if (roles == null) {
            return List.of();
        }

        return roles.stream()
                .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }
}
