package com.dataflare.event.application;

import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class EventNotificationFacade {

    private final FlaringEventService flaringEventService;

    public EventNotificationFacade(FlaringEventService flaringEventService) {
        this.flaringEventService = flaringEventService;
    }

    @Transactional(readOnly = true)
    public FlaringEventDetail getEvent(UUID eventId) {
        return flaringEventService.getEvent(eventId);
    }
}