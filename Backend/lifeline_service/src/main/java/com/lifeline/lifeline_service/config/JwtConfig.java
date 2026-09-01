package com.lifeline.lifeline_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Binds jwt.secret. This MUST be identical to auth_service's jwt.secret —
 * auth_service signs tokens with it, lifeline_service only verifies them.
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    private String secret;
}
