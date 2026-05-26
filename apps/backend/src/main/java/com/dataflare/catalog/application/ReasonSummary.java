package com.dataflare.catalog.application;

import com.dataflare.catalog.domain.CatalogStatus;
import java.time.Instant;
import java.util.UUID;

public record ReasonSummary(
UUID id,
String code,
String name,
String description,
CatalogStatus status,
Instant createdAt,
Instant updatedAt
) {
}