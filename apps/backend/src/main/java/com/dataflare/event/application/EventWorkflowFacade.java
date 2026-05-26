package com.dataflare.event.application;

import com.dataflare.event.domain.EventStatus;
import com.dataflare.event.infrastructure.FlaringEventEntity;
import com.dataflare.event.infrastructure.FlaringEventRepository;
import com.dataflare.identity.domain.AuthenticatedUser;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class EventWorkflowFacade {

    private final FlaringEventRepository flaringEventRepository;

    public EventWorkflowFacade(FlaringEventRepository flaringEventRepository) {
        this.flaringEventRepository = flaringEventRepository;
    }

    @Transactional
    public void markUnderReview(UUID eventId, AuthenticatedUser authenticatedUser) {
        transition(eventId, EventStatus.SUBMITTED, EventStatus.UNDER_REVIEW, "start review", authenticatedUser);
    }

    @Transactional
    public void markSentBack(UUID eventId, AuthenticatedUser authenticatedUser) {
        transition(eventId, EventStatus.UNDER_REVIEW, EventStatus.SENT_BACK, "send back", authenticatedUser);
    }

    @Transactional
    public void markApproved(UUID eventId, AuthenticatedUser authenticatedUser) {
        transition(eventId, EventStatus.UNDER_REVIEW, EventStatus.APPROVED, "approve", authenticatedUser);
    }

    @Transactional
    public void markRejected(UUID eventId, AuthenticatedUser authenticatedUser) {
        transition(eventId, EventStatus.UNDER_REVIEW, EventStatus.REJECTED, "reject", authenticatedUser);
    }

    private void transition(
        UUID eventId,
        EventStatus expectedStatus,
        EventStatus targetStatus,
        String action,
        AuthenticatedUser authenticatedUser
    ) {
        FlaringEventEntity event = flaringEventRepository.findById(eventId)
            .orElseThrow(() -> new EventNotFoundException(eventId));

        if (event.getStatus() != expectedStatus) {
            throw new EventStateConflictException(eventId, event.getStatus(), action);
        }

        event.setStatus(targetStatus);
        event.setUpdatedByUserId(authenticatedUser.userId());
        flaringEventRepository.save(event);
    }
}