package com.lifeline.lifeline_service.config;

import com.lifeline.lifeline_service.ambulance.entity.Ambulance;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceRepository;
import com.lifeline.lifeline_service.driver.entity.Driver;
import com.lifeline.lifeline_service.driver.repository.DriverRepository;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import com.lifeline.lifeline_service.patient.entity.Patient;
import com.lifeline.lifeline_service.patient.repository.PatientRepository;
import com.lifeline.lifeline_service.trip.entity.Trip;
import com.lifeline.lifeline_service.trip.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketSubscriptionInterceptor implements ChannelInterceptor {

    private final JwtDecoder jwtDecoder;
    private final TripRepository tripRepository;
    private final PatientRepository patientRepository;
    private final DriverRepository driverRepository;
    private final AmbulanceRepository ambulanceRepository;
    private final OrganizationRepository organizationRepository;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null && StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            String destination = accessor.getDestination();
            if (destination != null && destination.startsWith("/topic/trip/")) {
                // Topic format: /topic/trip/{tripId}/location
                String[] parts = destination.split("/");
                if (parts.length >= 4) {
                    String tripId = parts[3];
                    validateSubscription(accessor, tripId);
                }
            }
        }
        return message;
    }

    private void validateSubscription(StompHeaderAccessor accessor, String tripId) {
        String authHeader = accessor.getFirstNativeHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new AccessDeniedException("Access denied: Missing or invalid token");
        }

        String token = authHeader.substring(7);
        Jwt jwt;
        try {
            jwt = jwtDecoder.decode(token);
        } catch (Exception ex) {
            throw new AccessDeniedException("Access denied: Invalid token signature");
        }

        Object userIdVal = jwt.getClaim("userId");
        if (userIdVal == null) {
            throw new AccessDeniedException("Access denied: Token does not contain userId claim");
        }
        Long userId = Long.valueOf(userIdVal.toString());

        List<String> roles = jwt.getClaimAsStringList("roles");
        if (roles == null) {
            roles = List.of();
        }

        // 1. SYSTEM_ADMIN bypass
        if (roles.stream().anyMatch(r -> r.equalsIgnoreCase("SYSTEM_ADMIN"))) {
            return;
        }

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new AccessDeniedException("Access denied: Trip not found"));

        // 2. Patient check
        Optional<Patient> patientOpt = patientRepository.findByUserId(userId);
        if (patientOpt.isPresent() && patientOpt.get().getPatientId().equals(trip.getPatientId())) {
            return;
        }

        // 3. Driver check
        Optional<Driver> driverOpt = driverRepository.findByUserId(userId);
        if (driverOpt.isPresent() && driverOpt.get().getDriverId().equals(trip.getDriverId())) {
            return;
        }

        // 4. Hospital / Ambulance organization check
        Optional<Organization> orgOpt = organizationRepository.findByUserId(userId);
        if (orgOpt.isPresent()) {
            String orgId = orgOpt.get().getOrganizationId();
            if (orgId.equals(trip.getHospitalOrganizationId())) {
                return;
            }
            if (trip.getAmbulanceId() != null) {
                Optional<Ambulance> ambulanceOpt = ambulanceRepository.findById(trip.getAmbulanceId());
                if (ambulanceOpt.isPresent() && orgId.equals(ambulanceOpt.get().getOrganizationId())) {
                    return;
                }
            }
        }

        throw new AccessDeniedException("Access denied: You are not authorized to subscribe to this topic");
    }
}
