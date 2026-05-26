package com.dataflare.event.application;

import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class EventReportingFacade {

    private final FlaringEventService flaringEventService;
    private final EventAttachmentService eventAttachmentService;

    public EventReportingFacade(FlaringEventService flaringEventService, EventAttachmentService eventAttachmentService) {
        this.flaringEventService = flaringEventService;
        this.eventAttachmentService = eventAttachmentService;
    }

    @Transactional(readOnly = true)
    public FlaringEventDetail getEvent(UUID eventId) {
        return flaringEventService.getEvent(eventId);
    }

    @Transactional(readOnly = true)
    public int getAttachmentCount(UUID eventId) {
        return eventAttachmentService.listAttachments(eventId).size();
    }
}