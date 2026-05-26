package com.dataflare.workflow.api;

import com.dataflare.event.domain.EventStatus;
import com.dataflare.workflow.application.WorkflowInboxItem;
import com.dataflare.workflow.domain.WorkflowStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record WorkflowInboxResponse(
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

    public static WorkflowInboxResponse from(WorkflowInboxItem item) {
        return new WorkflowInboxResponse(
            item.eventId(),
            item.workflowId(),
            item.unitId(),
            item.unitCode(),
            item.unitName(),
            item.equipmentId(),
            item.equipmentCode(),
            item.equipmentName(),
            item.reasonId(),
            item.reasonCode(),
            item.reasonName(),
            item.occurredAt(),
            item.burnedVolume(),
            item.description(),
            item.eventStatus(),
            item.workflowStatus(),
            item.submissionCount(),
            item.attachmentCount(),
            item.submittedAt(),
            item.lastWorkflowActionAt(),
            item.createdAt(),
            item.updatedAt()
        );
    }
}