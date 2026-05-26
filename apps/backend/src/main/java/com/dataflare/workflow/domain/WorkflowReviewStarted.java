package com.dataflare.workflow.domain;

import java.time.Instant;
import java.util.UUID;

public record WorkflowReviewStarted(
    UUID workflowId,
    UUID eventId,
    UUID actorUserId,
    Instant occurredOn
) {
}