package com.dataflare.workflow.application;

import java.util.UUID;

public class WorkflowNotFoundException extends RuntimeException {

    public WorkflowNotFoundException(UUID eventId) {
        super("Workflow for event '%s' was not found.".formatted(eventId));
    }
}