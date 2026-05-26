package com.dataflare.event.api;

import com.dataflare.event.application.FlaringEventDetail;
import com.dataflare.event.domain.EventStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FlaringEventResponse(
    UUID id,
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
    UUID createdByUserId,
    UUID updatedByUserId,
    UUID submittedByUserId,
    Instant submittedAt,
    Instant createdAt,
    Instant updatedAt
) {
    public static FlaringEventResponse from(FlaringEventDetail detail) {
        return new FlaringEventResponse(
            detail.id(),
            detail.unitId(),
            detail.unitCode(),
            detail.unitName(),
            detail.equipmentId(),
            detail.equipmentCode(),
            detail.equipmentName(),
            detail.reasonId(),
            detail.reasonCode(),
            detail.reasonName(),
            detail.occurredAt(),
            detail.burnedVolume(),
            detail.description(),
            detail.status(),
            detail.createdByUserId(),
            detail.updatedByUserId(),
            detail.submittedByUserId(),
            detail.submittedAt(),
            detail.createdAt(),
            detail.updatedAt()
        );
    }
}