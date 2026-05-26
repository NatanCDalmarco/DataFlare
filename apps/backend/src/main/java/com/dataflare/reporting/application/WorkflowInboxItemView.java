package com.dataflare.reporting.application;

import com.dataflare.event.domain.EventStatus;
import com.dataflare.workflow.domain.WorkflowStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record WorkflowInboxItemView(
    UUID eventId,
    UUID workflowId,
    UUID unitId,
    String unitCode,
    String unitName,
    UUID equipmentId,
    String equipmentCode,
    String equipmentName,
    UUID reasonId,
    String reasonCode,
    String reasonName,
    Instant occurredAt,
    BigDecimal burnedVolume,
    String description,
    EventStatus eventStatus,
    WorkflowStatus workflowStatus,
    int submissionCount,
    int attachmentCount,
    Instant submittedAt,
    Instant lastWorkflowActionAt,
    Instant createdAt,
    Instant updatedAt
) {
}