package com.dataflare.audit.application;

import com.dataflare.audit.domain.AuditActionType;
import com.dataflare.audit.domain.AuditAggregateType;
import com.dataflare.audit.domain.AuditSourceModule;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;
import java.util.UUID;

public record AuditRecordView(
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
}
