package com.lifeline.auth_service.refresh_token.service;

import com.lifeline.auth_service.config.JwtConfig;
import com.lifeline.auth_service.exception.AuthenticationException;
import com.lifeline.auth_service.refresh_token.entity.RefreshToken;
import com.lifeline.auth_service.refresh_token.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

/**
 * Refresh tokens are high-entropy random values (64 random bytes, base64-encoded
 * to ~86 chars) - NOT low-entropy human passwords. They are hashed with SHA-256
 * rather than BCrypt for two reasons:
 *  1. BCrypt has a hard 72-BYTE input limit and throws on anything longer,
 *     which an 86-char base64 token always exceeds.
 *  2. SHA-256 is deterministic, so the hash can be looked up directly by an
 *     indexed query instead of scanning every token in the table and calling
 *     a slow, salted BCrypt "matches" comparison on each one.
 * The token itself already has ~512 bits of entropy, so it does not need
 * BCrypt's per-hash random salt or deliberately slow work factor.
 */
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtConfig jwtConfig;
    private final SecureRandom random = new SecureRandom();

    /** Returns the RAW refresh token to hand back to the client. Only the SHA-256 hash is persisted. */
    public String issueToken(Long userId, String deviceName, String ipAddress) {
        byte[] bytes = new byte[64];
        random.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        RefreshToken token = RefreshToken.builder()
                .userId(userId)
                .tokenHash(hash(rawToken))
                .expiresAt(LocalDateTime.now().plusSeconds(jwtConfig.getRefreshTokenExpirationMs() / 1000))
                .deviceName(deviceName)
                .ipAddress(ipAddress)
                .build();

        refreshTokenRepository.save(token);
        return rawToken;
    }

    public RefreshToken validateAndGet(String rawToken) {
        RefreshToken token = refreshTokenRepository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new AuthenticationException("Invalid or expired refresh token"));

        if (token.getRevokedAt() != null) {
            throw new AuthenticationException("Invalid or expired refresh token");
        }
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new AuthenticationException("Invalid or expired refresh token");
        }
        return token;
    }

    public void revoke(String tokenId) {
        refreshTokenRepository.findById(tokenId).ifPresent(t -> {
            t.setRevokedAt(LocalDateTime.now());
            refreshTokenRepository.save(t);
        });
    }

    @org.springframework.transaction.annotation.Transactional
    public void revokeAllForUser(Long userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }

    private String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}
