package com.dataflare.workflow.application;

import com.dataflare.workflow.domain.WorkflowStatus;
import java.util.UUID;

public class WorkflowStateConflictException extends RuntimeException {

    public WorkflowStateConflictException(UUID eventId, WorkflowStatus currentStatus, String attemptedAction) {
        super("Workflow for event '%s' is in status '%s' and cannot perform action '%s'."
            .formatted(eventId, currentStatus, attemptedAction));
    }
}