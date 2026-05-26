package com.dataflare.catalog.api;

import com.dataflare.catalog.application.EquipmentSummary;
import com.dataflare.catalog.domain.CatalogStatus;
import java.time.Instant;
import java.util.UUID;

public record EquipmentResponse(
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
public static EquipmentResponse from(EquipmentSummary summary) {
return new EquipmentResponse(
summary.id(),
summary.unitId(),
summary.unitCode(),
summary.unitName(),
summary.code(),
summary.name(),
summary.status(),
summary.createdAt(),
summary.updatedAt()
);
}
}