package com.dataflare.workflow.application;

import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class WorkflowNotificationFacade {

    private final WorkflowService workflowService;

    public WorkflowNotificationFacade(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @Transactional(readOnly = true)
    public WorkflowDetail getWorkflow(UUID eventId) {
        return workflowService.getWorkflow(eventId);
    }
}