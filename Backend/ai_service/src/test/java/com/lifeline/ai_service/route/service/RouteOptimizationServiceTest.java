package com.lifeline.ai_service.route.service;

import com.lifeline.ai_service.route.client.RoutingProviderClient;
import com.lifeline.ai_service.route.dto.RouteOptimizationRequest;
import com.lifeline.ai_service.route.dto.RouteOptimizationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RouteOptimizationServiceTest {

    private RouteOptimizationService service;

    @Mock
    private RoutingProviderClient routingClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new RouteOptimizationService(routingClient);
    }

    @Test
    void testCalculateRoute_Success() {
        RouteOptimizationRequest request = RouteOptimizationRequest.builder()
                .originLatitude(BigDecimal.valueOf(11.0168))
                .originLongitude(BigDecimal.valueOf(76.9558))
                .destinationLatitude(BigDecimal.valueOf(11.0250))
                .destinationLongitude(BigDecimal.valueOf(76.9650))
                .build();

        RoutingProviderClient.OSRMRouteResult mockResult = 
                new RoutingProviderClient.OSRMRouteResult(4721.5, 482.1);

        when(routingClient.getRoute(any(), any(), any(), any())).thenReturn(mockResult);

        RouteOptimizationResponse response = service.calculateRoute(request);

        assertNotNull(response);
        assertTrue(response.isRouteAvailable());
        assertEquals(4.72, response.getRoadDistanceKm()); // 4721.5m -> 4.72km
        assertEquals(8, response.getEstimatedDurationMinutes()); // 482.1s -> 8m
    }

    @Test
    void testCalculateRoute_FailureFallback() {
        RouteOptimizationRequest request = RouteOptimizationRequest.builder()
                .originLatitude(BigDecimal.valueOf(11.0168))
                .originLongitude(BigDecimal.valueOf(76.9558))
                .destinationLatitude(BigDecimal.valueOf(11.0250))
                .destinationLongitude(BigDecimal.valueOf(76.9650))
                .build();

        when(routingClient.getRoute(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("OSRM provider offline"));

        RouteOptimizationResponse response = service.calculateRoute(request);

        assertNotNull(response);
        assertFalse(response.isRouteAvailable());
        assertEquals(0.0, response.getRoadDistanceKm());
        assertEquals(0, response.getEstimatedDurationMinutes());
    }

    @Test
    void testCalculateRoute_InvalidCoordinates() {
        RouteOptimizationRequest request = RouteOptimizationRequest.builder()
                .originLatitude(BigDecimal.valueOf(100.0)) // Invalid > 90
                .originLongitude(BigDecimal.valueOf(76.9558))
                .destinationLatitude(BigDecimal.valueOf(11.0250))
                .destinationLongitude(BigDecimal.valueOf(76.9650))
                .build();

        assertThrows(IllegalArgumentException.class, () -> service.calculateRoute(request));
    }
}
