package com.dataflare.catalog.api;

import com.dataflare.catalog.application.OperationalUnitService;
import com.dataflare.catalog.domain.CatalogStatus;
import com.dataflare.shared.api.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/catalog/units", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Catalog Units", description = "Operational unit administration endpoints.")
@SecurityRequirement(name = "bearerAuth")
public class OperationalUnitController {

private final OperationalUnitService operationalUnitService;

public OperationalUnitController(OperationalUnitService operationalUnitService) {
this.operationalUnitService = operationalUnitService;
}

@GetMapping
@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'SUPERVISOR', 'MANAGER', 'AUDITOR')")
@Operation(summary = "List operational units with optional filters.")
public PageResponse<OperationalUnitResponse> listUnits(
@RequestParam(required = false) CatalogStatus status,
@RequestParam(required = false) String search,
@PageableDefault(size = 20) Pageable pageable
) {
return PageResponse.from(operationalUnitService.listUnits(status, search, pageable).map(OperationalUnitResponse::from));
}

@GetMapping("/{unitId}")
@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'SUPERVISOR', 'MANAGER', 'AUDITOR')")
@Operation(summary = "Return one operational unit by id.")
public OperationalUnitResponse getUnit(@Parameter(description = "Operational unit id") @PathVariable UUID unitId) {
return OperationalUnitResponse.from(operationalUnitService.getUnit(unitId));
}

@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
@ResponseStatus(HttpStatus.CREATED)
@PreAuthorize("hasRole('ADMIN')")
@Operation(summary = "Create an operational unit.")
public OperationalUnitResponse createUnit(@Valid @RequestBody OperationalUnitRequest request) {
return OperationalUnitResponse.from(operationalUnitService.createUnit(request.code(), request.name(), request.status()));
}

@PutMapping(path = "/{unitId}", consumes = MediaType.APPLICATION_JSON_VALUE)
@PreAuthorize("hasRole('ADMIN')")
@Operation(summary = "Update an operational unit.")
public OperationalUnitResponse updateUnit(@PathVariable UUID unitId, @Valid @RequestBody OperationalUnitRequest request) {
return OperationalUnitResponse.from(operationalUnitService.updateUnit(unitId, request.code(), request.name(), request.status()));
}
}