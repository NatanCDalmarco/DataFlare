package com.dataflare.workflow.application;

import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class WorkflowReportingFacade {

    private final WorkflowService workflowService;

    public WorkflowReportingFacade(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @Transactional(readOnly = true)
    public Optional<WorkflowDetail> findWorkflow(UUID eventId) {
        return workflowService.findWorkflowDetail(eventId);
    }
}