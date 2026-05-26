package com.dataflare.catalog.application;

import com.dataflare.catalog.domain.CatalogStatus;
import java.time.Instant;
import java.util.UUID;

public record EquipmentSummary(
UUID id,
UUID unitId,
String unitCode,
String unitName,
String code,
String name,
CatalogStatus status,
Instant createdAt,
Instant updatedAt
) {
}