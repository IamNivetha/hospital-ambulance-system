package com.lifeline.lifeline_service.trip.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class AmbulanceAssignedEvent extends ApplicationEvent {
    private final String tripId;
    private final String driverId;
    private final String ambulanceId;

    public AmbulanceAssignedEvent(Object source, String tripId, String driverId, String ambulanceId) {
        super(source);
        this.tripId = tripId;
        this.driverId = driverId;
        this.ambulanceId = ambulanceId;
    }
}
