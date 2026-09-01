package com.lifeline.auth_service.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "app.otp")
public class OtpConfig {
    private int length = 6;
    private int expiryMinutes = 5;
    private int maxAttempts = 5;
}
