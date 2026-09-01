package com.lifeline.lifeline_service.config;

import tools.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * DEBUG ONLY - not for production.
 *
 * v2: also replicates Spring Security's own DefaultBearerTokenResolver
 * regex against the raw header, so we can tell you definitively whether
 * Spring even recognised your header as a bearer token at all - this is
 * what catches invisible/trailing characters that look fine on screen
 * but break the strict ^Bearer <token>$ pattern Spring requires.
 *
 * WIRE-UP: same as before, no changes needed to SecurityConfig.java -
 * just replace the old DebugAuthenticationEntryPoint.java with this file.
 *
 * Remove this class (and its wiring in SecurityConfig) once the bug is found.
 */
@Component
public class DebugAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final Logger log =
            LoggerFactory.getLogger(DebugAuthenticationEntryPoint.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    // This is the EXACT pattern Spring Security's DefaultBearerTokenResolver
    // uses internally. If this doesn't match, Spring silently treats the
    // request as if no token was sent at all - no signature check ever runs.
    private static final Pattern BEARER_PATTERN =
            Pattern.compile("^Bearer (?<token>[a-zA-Z0-9-._~+/]+=*)$", Pattern.CASE_INSENSITIVE);

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {

        String reason = authException.getMessage();

        if (authException instanceof OAuth2AuthenticationException oauthEx
                && oauthEx.getError() != null) {
            reason = oauthEx.getError().getErrorCode()
                    + " - "
                    + oauthEx.getError().getDescription();
        }

        String authHeader = request.getHeader("Authorization");

        Map<String, Object> diagnostics = new LinkedHashMap<>();

        if (authHeader == null) {
            diagnostics.put("headerPresent", false);
        } else {
            diagnostics.put("headerPresent", true);
            diagnostics.put("rawHeaderLength", authHeader.length());

            Matcher matcher = BEARER_PATTERN.matcher(authHeader);
            boolean matchesSpringPattern = matcher.matches();
            diagnostics.put("matchesSpringBearerPattern", matchesSpringPattern);

            if (matchesSpringPattern) {
                diagnostics.put("extractedTokenLength", matcher.group("token").length());
            } else {
                // Show the first and last 5 characters with their exact
                // char codes, so invisible whitespace/newlines become visible.
                diagnostics.put("first10CharCodes", charCodes(authHeader, 0, Math.min(10, authHeader.length())));
                diagnostics.put("last10CharCodes", charCodes(authHeader, Math.max(0, authHeader.length() - 10), authHeader.length()));
                diagnostics.put("startsWithBearerSpace", authHeader.startsWith("Bearer "));
                diagnostics.put("containsNewline", authHeader.contains("\n") || authHeader.contains("\r"));
                diagnostics.put("trimmedLengthDiffersFromRaw", authHeader.trim().length() != authHeader.length());
            }
        }

        log.error(
                "401 on {} {} - reason: {} | diagnostics: {}",
                request.getMethod(),
                request.getRequestURI(),
                reason,
                diagnostics
        );

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", HttpStatus.UNAUTHORIZED.value());
        body.put("error", "Unauthorized");
        body.put("reason", reason);
        body.put("diagnostics", diagnostics);

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), body);
    }

    private String charCodes(String s, int from, int to) {
        StringBuilder sb = new StringBuilder();
        for (int i = from; i < to; i++) {
            char c = s.charAt(i);
            sb.append("'").append(c).append("'(").append((int) c).append(") ");
        }
        return sb.toString();
    }
}