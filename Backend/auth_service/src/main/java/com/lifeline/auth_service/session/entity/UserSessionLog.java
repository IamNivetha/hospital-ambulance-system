package com.lifeline.auth_service.session.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_session_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSessionLog {

    @Id
    @Column(name = "session_id", columnDefinition = "CHAR(36)")
    private String sessionId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "login_time", nullable = false)
    private LocalDateTime loginTime;

    @Column(name = "logout_time")
    private LocalDateTime logoutTime;

    @Column(name = "device_type", length = 50)
    private String deviceType;

    @Column(name = "device_name", length = 150)
    private String deviceName;

    @Column(name = "operating_system", length = 100)
    private String operatingSystem;

    @Column(name = "browser", length = 100)
    private String browser;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "refresh_token_id", columnDefinition = "CHAR(36)")
    private String refreshTokenId;

    @Enumerated(EnumType.STRING)
    @Column(name = "logout_reason")
    private LogoutReason logoutReason;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void ensureId() {
        if (sessionId == null) {
            sessionId = java.util.UUID.randomUUID().toString();
        }
    }
}
