package com.lifeline.lifeline_service.security;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

/**
 * NOTE: this is NOT the raw jjwt-based JwtService that auth_service has.
 * There's no io.jsonwebtoken dependency here at all — signature
 * verification is already done for us by Spring's oauth2-resource-server
 * support (see SecurityConfig#jwtDecoder) before a request ever reaches a
 * controller. By the time code here runs, `Jwt` is guaranteed valid.
 *
 * This class just knows the shape of the claims auth_service puts on the
 * token (userId, publicId, subject) and reads them out with the right types.
 */
@Service
public class JwtService {

    public Long extractUserId(Jwt jwt) {
        Object userId = jwt.getClaim("userId");
        return userId == null ? null : Long.valueOf(userId.toString());
    }

    public String extractPublicId(Jwt jwt) {
        return jwt.getClaimAsString("publicId");
    }

    public String extractUsername(Jwt jwt) {
        return jwt.getSubject();
    }
}
