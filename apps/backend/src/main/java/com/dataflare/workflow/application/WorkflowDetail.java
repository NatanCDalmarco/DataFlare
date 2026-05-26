package com.dataflare.workflow.application;

import com.dataflare.workflow.domain.WorkflowStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record WorkflowDetail(
    UUID workflowId,
    UUID eventId,
    WorkflowStatus status,
    int submissionCount,
    Instant lastActionAt,
    Instant createdAt,
    Instant updatedAt,
    List<WorkflowDecisionDetail> decisions
) {
}