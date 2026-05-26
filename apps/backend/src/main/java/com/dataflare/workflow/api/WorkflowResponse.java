package com.dataflare.workflow.api;

import com.dataflare.workflow.application.WorkflowDetail;
import com.dataflare.workflow.domain.WorkflowStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record WorkflowResponse(
    UUID workflowId,
    UUID eventId,
    WorkflowStatus status,
    int submissionCount,
    Instant lastActionAt,
    Instant createdAt,
    Instant updatedAt,
    List<WorkflowDecisionResponse> decisions
) {
    public static WorkflowResponse from(WorkflowDetail detail) {
        return new WorkflowResponse(
            detail.workflowId(),
            detail.eventId(),
            detail.status(),
            detail.submissionCount(),
            detail.lastActionAt(),
            detail.createdAt(),
            detail.updatedAt(),
            detail.decisions().stream().map(WorkflowDecisionResponse::from).toList()
        );
    }
}