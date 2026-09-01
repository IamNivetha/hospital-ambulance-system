package com.lifeline.lifeline_service.ambulance.client;

import com.lifeline.lifeline_service.ambulance.dto.AiRouteOptimizationRequest;
import com.lifeline.lifeline_service.ambulance.dto.AiRouteOptimizationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class AiRouteServiceClient {

    @Value("${ai.service.base-url:http://localhost:8082}")
    private String baseUrl;

    @Value("${ai.service.timeout-seconds:12}")
    private int timeoutSeconds;

    public AiRouteOptimizationResponse calculateRoute(BigDecimal originLat, BigDecimal originLng,
                                                      BigDecimal destLat, BigDecimal destLng) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutSeconds * 1000);
        factory.setReadTimeout(timeoutSeconds * 1000);
        RestTemplate restTemplate = new RestTemplate(factory);

        String url = baseUrl + "/api/ai/routes/optimize";
        log.info("Sending routing request to AI Service at {}", url);

        AiRouteOptimizationRequest request = AiRouteOptimizationRequest.builder()
                .originLatitude(originLat)
                .originLongitude(originLng)
                .destinationLatitude(destLat)
                .destinationLongitude(destLng)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<AiRouteOptimizationRequest> entity = new HttpEntity<>(request, headers);

        try {
            return restTemplate.postForObject(url, entity, AiRouteOptimizationResponse.class);
        } catch (Exception e) {
            log.error("Failed to query routing API from AI service: {}", e.getMessage(), e);
            // Return unavailable response instead of propagating exception to prevent dispatch failure
            return AiRouteOptimizationResponse.builder()
                    .roadDistanceKm(0.0)
                    .estimatedDurationMinutes(0)
                    .routeAvailable(false)
                    .build();
        }
    }
}
