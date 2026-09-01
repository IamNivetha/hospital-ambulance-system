package com.lifeline.ai_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "routing")
@Data
public class RoutingConfig {
    private String baseUrl = "http://router.project-osrm.org";
    private int timeoutSeconds = 5;
}
