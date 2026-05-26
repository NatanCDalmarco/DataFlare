package com.dataflare.catalog.api;

import com.dataflare.catalog.application.ReasonSummary;
import com.dataflare.catalog.domain.CatalogStatus;
import java.time.Instant;
import java.util.UUID;

public record ReasonResponse(
UUID id,
String code,
String name,
String description,
CatalogStatus status,
Instant createdAt,
Instant updatedAt
) {
public static ReasonResponse from(ReasonSummary summary) {
return new ReasonResponse(
summary.id(),
summary.code(),
summary.name(),
summary.description(),
summary.status(),
summary.createdAt(),
summary.updatedAt()
);
}
}