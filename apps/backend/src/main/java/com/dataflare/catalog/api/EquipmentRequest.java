package com.dataflare.catalog.api;

import com.dataflare.catalog.domain.CatalogStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record EquipmentRequest(
@NotNull
UUID unitId,
@NotBlank
@Size(max = 60)
String code,
@NotBlank
@Size(max = 150)
String name,
@NotNull
CatalogStatus status
) {
}