package com.dataflare.event.application;

import com.dataflare.event.domain.EventStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FlaringEventDetail(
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
}