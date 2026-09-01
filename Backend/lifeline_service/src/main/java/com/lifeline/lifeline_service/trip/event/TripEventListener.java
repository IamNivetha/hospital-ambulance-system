package com.lifeline.lifeline_service.trip.event;

import com.lifeline.lifeline_service.ambulance.service.AmbulanceDispatchService;
import com.lifeline.lifeline_service.hospital.service.HospitalSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class TripEventListener {

    private final AmbulanceDispatchService ambulanceDispatchService;
    private final HospitalSearchService hospitalSearchService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleTripCreated(TripCreatedEvent event) {
        log.info("TripCreatedEvent received AFTER_COMMIT for tripId: {}", event.getTripId());
        ambulanceDispatchService.startSearch(event.getTripId(), event.getRequestId());
        hospitalSearchService.startSearch(event.getTripId(), event.getRequestId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAmbulanceOfferCreated(AmbulanceOfferCreatedEvent event) {
        log.info("NOTIFICATION: Dispatch offer sent to driver {} for trip {}", event.getDriverId(), event.getTripId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAmbulanceAssigned(AmbulanceAssignedEvent event) {
        log.info("NOTIFICATION: Driver {} has accepted and is assigned to trip {} with ambulance {}",
                event.getDriverId(), event.getTripId(), event.getAmbulanceId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleTripCancelled(TripCancelledEvent event) {
        log.info("NOTIFICATION: Trip {} has been cancelled. Reason: {}", event.getTripId(), event.getReason());
    }
}
