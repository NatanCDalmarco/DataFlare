package com.dataflare.workflow.domain;

import java.time.Instant;
import java.util.UUID;

public record WorkflowApproved(
    UUID workflowId,
    UUID eventId,
    UUID actorUserId,
    Instant occurredOn
) {
}