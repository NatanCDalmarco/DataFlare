package com.dataflare.workflow.api;

import com.dataflare.workflow.application.WorkflowDecisionDetail;
import com.dataflare.workflow.domain.WorkflowActionType;
import com.dataflare.workflow.domain.WorkflowStatus;
import java.time.Instant;
import java.util.UUID;

public record WorkflowDecisionResponse(
    UUID id,
    WorkflowActionType actionType,
    WorkflowStatus fromStatus,
    WorkflowStatus toStatus,
    UUID actorUserId,
    String actorDisplayName,
    String actorEmail,
    String justification,
    Instant createdAt
) {
    public static WorkflowDecisionResponse from(WorkflowDecisionDetail detail) {
        return new WorkflowDecisionResponse(
            detail.id(),
            detail.actionType(),
            detail.fromStatus(),
            detail.toStatus(),
            detail.actorUserId(),
            detail.actorDisplayName(),
            detail.actorEmail(),
            detail.justification(),
            detail.createdAt()
        );
    }
}