package com.lifeline.lifeline_service.config;

import com.lifeline.lifeline_service.common.security.JwtAuthConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    @Value("${jwt.secret}")
    private String jwtSecret;

    private final JwtAuthConverter jwtAuthConverter;

    private final DebugAuthenticationEntryPoint debugAuthenticationEntryPoint;

    private static final String[] PUBLIC_ENDPOINTS = {
            "/actuator/health",
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/swagger-ui.html",
            "/api/payments/webhook/razorpay",
            "/ws-dispatch/**"
    };

    // ================================================================
    // JWT DECODER
    // ================================================================

    @Bean
    public JwtDecoder jwtDecoder() {

        SecretKeySpec key = new SecretKeySpec(
                jwtSecret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );

        return NimbusJwtDecoder
                .withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    // ================================================================
    // SECURITY FILTER CHAIN
    // ================================================================

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http)
            throws Exception {

        http

                // ----------------------------------------------------
                // CSRF
                // ----------------------------------------------------

                .csrf(csrf -> csrf.disable())

                // ----------------------------------------------------
                // SESSION
                // ----------------------------------------------------

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // ----------------------------------------------------
                // AUTHORIZATION
                // ----------------------------------------------------

                .authorizeHttpRequests(auth -> auth

                        // Public endpoints
                        .requestMatchers(PUBLIC_ENDPOINTS)
                        .permitAll()

                        // ------------------------------------------------
                        // Everything else requires authentication
                        // ------------------------------------------------

                        .anyRequest()
                        .authenticated()
                )

                // ----------------------------------------------------
                // JWT RESOURCE SERVER
                // ----------------------------------------------------

                .oauth2ResourceServer(oauth2 -> oauth2

                        .jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthConverter
                                )
                        )

                        .authenticationEntryPoint(
                                debugAuthenticationEntryPoint
                        )
                );

        return http.build();
    }
}