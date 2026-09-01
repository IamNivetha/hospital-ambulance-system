package com.lifeline.lifeline_service.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Datasource connection itself is auto-configured from application.properties
 * (spring.datasource.*) — no bean needed for that. This class just switches
 * on JPA auditing so future entities can use @CreatedDate / @LastModifiedDate
 * if wanted, alongside the MySQL DEFAULT CURRENT_TIMESTAMP columns already
 * in the schema.
 */
@Configuration
@EnableJpaAuditing
public class DatabaseConfig {
}
