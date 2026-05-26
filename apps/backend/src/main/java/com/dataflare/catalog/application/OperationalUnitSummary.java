package com.dataflare.catalog.application;

import com.dataflare.catalog.domain.CatalogStatus;
import java.time.Instant;
import java.util.UUID;

public record OperationalUnitSummary(
UUID id,
String code,
String name,
CatalogStatus status,
Instant createdAt,
Instant updatedAt
) {
}