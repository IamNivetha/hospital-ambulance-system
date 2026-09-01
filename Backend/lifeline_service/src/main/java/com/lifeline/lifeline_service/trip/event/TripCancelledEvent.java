package com.lifeline.lifeline_service.trip.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class TripCancelledEvent extends ApplicationEvent {
    private final String tripId;
    private final String reason;

    public TripCancelledEvent(Object source, String tripId, String reason) {
        super(source);
        this.tripId = tripId;
        this.reason = reason;
    }
}
