package com.dataflare.reporting.api;

import com.dataflare.event.domain.EventStatus;
import com.dataflare.reporting.application.EventReportView;
import com.dataflare.workflow.domain.WorkflowStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record EventReportResponse(
    UUID eventId,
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
    EventStatus status,
    UUID workflowId,
    WorkflowStatus workflowStatus,
    int submissionCount,
    int attachmentCount,
    Instant submittedAt,
    Instant lastWorkflowActionAt,
    Instant createdAt,
    Instant updatedAt
) {

    public static EventReportResponse from(EventReportView view) {
        return new EventReportResponse(
            view.eventId(),
            view.unitId(),
            view.unitCode(),
            view.unitName(),
            view.equipmentId(),
            view.equipmentCode(),
            view.equipmentName(),
            view.reasonId(),
            view.reasonCode(),
            view.reasonName(),
            view.occurredAt(),
            view.burnedVolume(),
            view.description(),
            view.status(),
            view.workflowId(),
            view.workflowStatus(),
            view.submissionCount(),
            view.attachmentCount(),
            view.submittedAt(),
            view.lastWorkflowActionAt(),
            view.createdAt(),
            view.updatedAt()
        );
    }
}