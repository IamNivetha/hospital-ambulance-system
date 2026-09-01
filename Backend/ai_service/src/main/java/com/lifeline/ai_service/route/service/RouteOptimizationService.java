package com.lifeline.ai_service.route.service;

import com.lifeline.ai_service.exception.AiServiceException;
import com.lifeline.ai_service.route.client.RoutingProviderClient;
import com.lifeline.ai_service.route.dto.RouteOptimizationRequest;
import com.lifeline.ai_service.route.dto.RouteOptimizationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
@Slf4j
public class RouteOptimizationService {

    private final RoutingProviderClient routingClient;

    public RouteOptimizationResponse calculateRoute(RouteOptimizationRequest request) {
        validateCoordinates(request.getOriginLatitude(), request.getOriginLongitude());
        validateCoordinates(request.getDestinationLatitude(), request.getDestinationLongitude());

        try {
            RoutingProviderClient.OSRMRouteResult result = routingClient.getRoute(
                    request.getOriginLatitude(), request.getOriginLongitude(),
                    request.getDestinationLatitude(), request.getDestinationLongitude()
            );

            // Convert meters to kilometers (rounded to 2 decimal places)
            double distanceKm = BigDecimal.valueOf(result.distanceMeters() / 1000.0)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();

            // Convert seconds to minutes (rounded to nearest integer)
            int durationMinutes = (int) Math.round(result.durationSeconds() / 60.0);

            return RouteOptimizationResponse.builder()
                    .roadDistanceKm(distanceKm)
                    .estimatedDurationMinutes(durationMinutes)
                    .routeAvailable(true)
                    .build();

        } catch (Exception e) {
            log.error("Failed to optimize route from {} to {}: {}", 
                    request.getOriginLatitude() + "," + request.getOriginLongitude(),
                    request.getDestinationLatitude() + "," + request.getDestinationLongitude(),
                    e.getMessage()
            );
            return RouteOptimizationResponse.builder()
                    .roadDistanceKm(0.0)
                    .estimatedDurationMinutes(0)
                    .routeAvailable(false)
                    .build();
        }
    }

    private void validateCoordinates(BigDecimal lat, BigDecimal lng) {
        if (lat == null || lng == null) {
            throw new IllegalArgumentException("Coordinates cannot be null");
        }
        if (lat.doubleValue() < -90.0 || lat.doubleValue() > 90.0) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90 degrees");
        }
        if (lng.doubleValue() < -180.0 || lng.doubleValue() > 180.0) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180 degrees");
        }
    }
}
