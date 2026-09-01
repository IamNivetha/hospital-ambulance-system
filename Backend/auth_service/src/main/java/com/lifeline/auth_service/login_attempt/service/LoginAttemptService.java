package com.lifeline.auth_service.login_attempt.service;

import com.lifeline.auth_service.login_attempt.entity.LoginAttempt;
import com.lifeline.auth_service.login_attempt.entity.LoginAttemptStatus;
import com.lifeline.auth_service.login_attempt.repository.LoginAttemptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Internal helper used by AuthService to record login attempts.
 * There is no public controller for this - it is not meant to be
 * called directly by clients, only from the login flow.
 */
@Service
@RequiredArgsConstructor
public class LoginAttemptService {

    private static final int LOCKOUT_THRESHOLD = 5;
    private static final int LOCKOUT_WINDOW_MINUTES = 15;

    private final LoginAttemptRepository loginAttemptRepository;

    public void recordSuccess(String identifier, String ipAddress) {
        save(identifier, ipAddress, LoginAttemptStatus.SUCCESS, null);
    }

    public void recordFailure(String identifier, String ipAddress, String failureReason) {
        save(identifier, ipAddress, LoginAttemptStatus.FAILED, failureReason);
    }

    public void recordLocked(String identifier, String ipAddress, String failureReason) {
        save(identifier, ipAddress, LoginAttemptStatus.LOCKED, failureReason);
    }

    /**
     * Returns true if the identifier has hit the failed-attempt threshold
     * within the lockout window and should be temporarily blocked.
     */
    public boolean isTemporarilyLocked(String identifier) {
        LocalDateTime windowStart = LocalDateTime.now().minusMinutes(LOCKOUT_WINDOW_MINUTES);
        long recentFailures = loginAttemptRepository.countByIdentifierAndStatusAndCreatedAtAfter(
                identifier, LoginAttemptStatus.FAILED, windowStart);
        return recentFailures >= LOCKOUT_THRESHOLD;
    }

    private void save(String identifier, String ipAddress, LoginAttemptStatus status, String failureReason) {
        LoginAttempt attempt = LoginAttempt.builder()
                .identifier(identifier)
                .ipAddress(ipAddress)
                .status(status)
                .failureReason(failureReason)
                .build();
        loginAttemptRepository.save(attempt);
    }
}
