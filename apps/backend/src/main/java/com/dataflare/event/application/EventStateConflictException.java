package com.dataflare.event.application;

import com.dataflare.event.domain.EventStatus;
import java.util.UUID;

public class EventStateConflictException extends RuntimeException {

    public EventStateConflictException(UUID eventId, EventStatus currentStatus, String attemptedAction) {
        super("Event '%s' is in status '%s' and cannot perform action '%s'.".formatted(eventId, currentStatus, attemptedAction));
    }
}