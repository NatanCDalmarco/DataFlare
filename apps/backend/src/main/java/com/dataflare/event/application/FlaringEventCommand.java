package com.dataflare.event.application;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FlaringEventCommand(
    UUID unitId,
    UUID equipmentId,
    UUID reasonId,
    Instant occurredAt,
    BigDecimal burnedVolume,
    String description
) {
}