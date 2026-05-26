package com.dataflare.catalog.api;

import com.dataflare.catalog.domain.CatalogStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReasonRequest(
@NotBlank
@Size(max = 60)
String code,
@NotBlank
@Size(max = 150)
String name,
@Size(max = 500)
String description,
@NotNull
CatalogStatus status
) {
}