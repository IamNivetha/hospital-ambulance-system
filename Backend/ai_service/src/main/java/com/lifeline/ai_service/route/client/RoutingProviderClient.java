package com.lifeline.ai_service.route.client;

import com.lifeline.ai_service.config.RoutingConfig;
import com.lifeline.ai_service.exception.AiServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class RoutingProviderClient {

    private final RoutingConfig config;

    /**
     * Call the routing engine to get distance (meters) and duration (seconds).
     * OSRM API expects coordinates in longitude,latitude order:
     * GET /route/v1/driving/{lng1},{lat1};{lng2},{lat2}?overview=false
     */
    public OSRMRouteResult getRoute(BigDecimal originLat, BigDecimal originLng, BigDecimal destLat, BigDecimal destLng) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(config.getTimeoutSeconds() * 1000);
        factory.setReadTimeout(config.getTimeoutSeconds() * 1000);
        RestTemplate restTemplate = new RestTemplate(factory);

        // OSRM requires: {lng1},{lat1};{lng2},{lat2}
        String url = String.format("%s/route/v1/driving/%s,%s;%s,%s?overview=false",
                config.getBaseUrl(),
                originLng.toPlainString(), originLat.toPlainString(),
                destLng.toPlainString(), destLat.toPlainString()
        );

        log.info("Querying routing provider at: {}", url);

        try {
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response == null || !"Ok".equals(response.get("code"))) {
                throw new AiServiceException("Routing provider returned error code or empty response: " + 
                        (response != null ? response.get("code") : "null"));
            }

            List<Map<String, Object>> routes = (List<Map<String, Object>>) response.get("routes");
            if (routes == null || routes.isEmpty()) {
                throw new AiServiceException("No routes returned from routing provider.");
            }

            Map<String, Object> route = routes.get(0);
            Number distanceObj = (Number) route.get("distance");
            Number durationObj = (Number) route.get("duration");

            if (distanceObj == null || durationObj == null) {
                throw new AiServiceException("Routing response details (distance/duration) are missing.");
            }

            double distanceMeters = distanceObj.doubleValue();
            double durationSeconds = durationObj.doubleValue();

            log.info("Successfully fetched route: distance = {} m, duration = {} s", distanceMeters, durationSeconds);
            return new OSRMRouteResult(distanceMeters, durationSeconds);

        } catch (Exception e) {
            log.error("Failed to query route from OSRM: {}", e.getMessage(), e);
            throw new AiServiceException("Routing service error: " + e.getMessage(), e);
        }
    }

    public static record OSRMRouteResult(double distanceMeters, double durationSeconds) {}
}
