package com.lifeline.lifeline_service.config;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.cfg.DateTimeFeature;

/**
 * Jackson 3 configuration for date/time serialization.
 *
 * Ensures LocalDateTime, Instant, LocalDate, etc.
 * are serialized as readable ISO-8601 strings
 * instead of timestamp/array representations.
 */
@Configuration
public class JacksonConfig {

    @Bean
    public JsonMapperBuilderCustomizer jacksonCustomizer() {
        return builder -> builder
                .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS);
    }
}