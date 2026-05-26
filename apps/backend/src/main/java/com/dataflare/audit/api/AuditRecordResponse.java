package com.dataflare.audit.api;

import com.dataflare.audit.application.AuditRecordView;
import com.dataflare.audit.domain.AuditActionType;
import com.dataflare.audit.domain.AuditAggregateType;
import com.dataflare.audit.domain.AuditSourceModule;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;
import java.util.UUID;

public record AuditRecordResponse(
    UUID id,
    AuditSourceModule sourceModule,
    AuditActionType actionType,
    AuditAggregateType aggregateType,
    UUID aggregateId,
    UUID actorUserId,
    String actorDisplayName,
    String actorEmail,
    String correlationId,
    JsonNode payload,
    Instant occurredAt,
    Instant recordedAt
) {
    public static AuditRecordResponse from(AuditRecordView view) {
        return new AuditRecordResponse(
            view.id(),
            view.sourceModule(),
            view.actionType(),
            view.aggregateType(),
            view.aggregateId(),
            view.actorUserId(),
            view.actorDisplayName(),
            view.actorEmail(),
            view.correlationId(),
            view.payload(),
            view.occurredAt(),
            view.recordedAt()
        );
    }
}
