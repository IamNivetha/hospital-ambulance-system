package com.lifeline.ai_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "openai")
@Data
public class OpenAiConfig {
    private String apiKey;
    private String model = "gpt-4o";
    private int timeoutSeconds = 10;
}
