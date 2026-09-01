package com.lifeline.auth_service.session.service;

import com.lifeline.auth_service.session.entity.LogoutReason;
import com.lifeline.auth_service.session.entity.UserSessionLog;
import com.lifeline.auth_service.session.repository.UserSessionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final UserSessionLogRepository sessionLogRepository;

    public UserSessionLog startSession(Long userId, String deviceType, String deviceName,
                                        String os, String browser, String ipAddress, String refreshTokenId) {
        UserSessionLog log = UserSessionLog.builder()
                .userId(userId)
                .loginTime(LocalDateTime.now())
                .deviceType(deviceType)
                .deviceName(deviceName)
                .operatingSystem(os)
                .browser(browser)
                .ipAddress(ipAddress)
                .refreshTokenId(refreshTokenId)
                .build();
        return sessionLogRepository.save(log);
    }

    public void endSession(String sessionId, LogoutReason reason) {
        sessionLogRepository.findById(sessionId).ifPresent(log -> {
            log.setLogoutTime(LocalDateTime.now());
            log.setLogoutReason(reason);
            sessionLogRepository.save(log);
        });
    }

    public List<UserSessionLog> getSessionsForUser(Long userId) {
        return sessionLogRepository.findByUserIdOrderByLoginTimeDesc(userId);
    }
}
