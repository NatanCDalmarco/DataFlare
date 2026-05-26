package com.dataflare.workflow.application;

import com.dataflare.workflow.domain.WorkflowActionType;
import com.dataflare.workflow.domain.WorkflowStatus;
import java.time.Instant;
import java.util.UUID;

public record WorkflowDecisionDetail(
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
}