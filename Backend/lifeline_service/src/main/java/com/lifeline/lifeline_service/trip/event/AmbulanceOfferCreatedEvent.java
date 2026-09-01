package com.lifeline.lifeline_service.trip.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class AmbulanceOfferCreatedEvent extends ApplicationEvent {
    private final String tripId;
    private final String driverId;

    public AmbulanceOfferCreatedEvent(Object source, String tripId, String driverId) {
        super(source);
        this.tripId = tripId;
        this.driverId = driverId;
    }
}
