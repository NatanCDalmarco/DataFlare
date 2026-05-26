package com.dataflare.workflow.application;

import com.dataflare.event.domain.EventSubmitted;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class WorkflowSubmissionFacade {

    private final WorkflowService workflowService;

    public WorkflowSubmissionFacade(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    public void synchronizeSubmission(UUID eventId, UUID actorUserId, Instant occurredOn) {
        workflowService.synchronizeSubmission(new EventSubmitted(eventId, actorUserId, occurredOn));
    }
}