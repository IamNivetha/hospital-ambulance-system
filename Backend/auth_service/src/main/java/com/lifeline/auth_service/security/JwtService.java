package com.lifeline.auth_service.security;

import com.lifeline.auth_service.config.JwtConfig;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtConfig jwtConfig;

    /**
     * Creates the signing key from the JWT secret.
     */
    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(
                jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8)
        );
    }

    /**
     * Generates the access token used by lifeline_service.
     *
     * Claims included:
     * - sub      -> login identifier / username
     * - userId   -> database user ID
     * - publicId -> public user ID
     * - roles    -> PATIENT, ADMIN, etc.
     * - type     -> ACCESS
     */
    public String generateAccessToken(
            UserDetails userDetails,
            Long userId,
            String publicId
    ) {

        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .map(authority ->
                        authority.startsWith("ROLE_")
                                ? authority.substring(5)
                                : authority
                )
                .collect(Collectors.toList());

        return Jwts.builder()
                .subject(userDetails.getUsername())

                .claims(Map.of(
                        "userId", userId,
                        "publicId", publicId,
                        "roles", roles,
                        "type", "ACCESS"
                ))

                .issuedAt(new Date())

                .expiration(
                        new Date(
                                System.currentTimeMillis()
                                        + jwtConfig.getAccessTokenExpirationMs()
                        )
                )

                // IMPORTANT:
                // Lifeline service validates using HS256.
                .signWith(signingKey(), Jwts.SIG.HS256)

                .compact();
    }

    /**
     * Extract username/login identifier from token.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extract user ID from token.
     */
    public Long extractUserId(String token) {
        Object userId = extractAllClaims(token).get("userId");

        return userId == null
                ? null
                : Long.valueOf(userId.toString());
    }

    /**
     * Check whether token belongs to the given user and is not expired.
     */
    public boolean isTokenValid(
            String token,
            UserDetails userDetails
    ) {

        final String username = extractUsername(token);

        return username.equals(userDetails.getUsername())
                && !isTokenExpired(token);
    }

    /**
     * Check whether token has expired.
     */
    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Extract expiration date.
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Generic claim extraction.
     */
    public <T> T extractClaim(
            String token,
            Function<Claims, T> claimsResolver
    ) {

        final Claims claims = extractAllClaims(token);

        return claimsResolver.apply(claims);
    }

    /**
     * Verify and parse the JWT.
     */
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}