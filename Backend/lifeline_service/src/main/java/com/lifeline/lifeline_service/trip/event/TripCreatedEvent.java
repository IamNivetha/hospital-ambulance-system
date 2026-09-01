package com.lifeline.lifeline_service.trip.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class TripCreatedEvent extends ApplicationEvent {
    private final String tripId;
    private final String requestId;

    public TripCreatedEvent(Object source, String tripId, String requestId) {
        super(source);
        this.tripId = tripId;
        this.requestId = requestId;
    }
}
