package com.dataflare.workflow.domain;

import java.time.Instant;
import java.util.UUID;

public record WorkflowSentBack(
    UUID workflowId,
    UUID eventId,
    UUID actorUserId,
    Instant occurredOn
) {
}