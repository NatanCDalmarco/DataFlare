package com.dataflare.reporting.application;

import com.dataflare.event.domain.EventStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record EventReportFilter(
    Instant from,
    Instant to,
    UUID unitId,
    UUID equipmentId,
    EventStatus status,
    BigDecimal minBurnedVolume,
    BigDecimal maxBurnedVolume
) {
}