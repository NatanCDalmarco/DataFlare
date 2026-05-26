package com.dataflare.catalog.api;

import com.dataflare.catalog.application.OperationalUnitSummary;
import com.dataflare.catalog.domain.CatalogStatus;
import java.time.Instant;
import java.util.UUID;

public record OperationalUnitResponse(
UUID id,
String code,
String name,
CatalogStatus status,
Instant createdAt,
Instant updatedAt
) {
public static OperationalUnitResponse from(OperationalUnitSummary summary) {
return new OperationalUnitResponse(
summary.id(),
summary.code(),
summary.name(),
summary.status(),
summary.createdAt(),
summary.updatedAt()
);
}
}