package com.dataflare.catalog.api;

import com.dataflare.catalog.application.EquipmentService;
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
@RequestMapping(path = "/api/v1/catalog/equipment", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Catalog Equipment", description = "Equipment administration endpoints.")
@SecurityRequirement(name = "bearerAuth")
public class EquipmentController {

private final EquipmentService equipmentService;

public EquipmentController(EquipmentService equipmentService) {
this.equipmentService = equipmentService;
}

@GetMapping
@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'SUPERVISOR', 'MANAGER', 'AUDITOR')")
@Operation(summary = "List equipment with optional filters.")
public PageResponse<EquipmentResponse> listEquipment(
@RequestParam(required = false) CatalogStatus status,
@RequestParam(required = false) UUID unitId,
@RequestParam(required = false) String search,
@PageableDefault(size = 20) Pageable pageable
) {
return PageResponse.from(equipmentService.listEquipment(status, unitId, search, pageable).map(EquipmentResponse::from));
}

@GetMapping("/{equipmentId}")
@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'SUPERVISOR', 'MANAGER', 'AUDITOR')")
@Operation(summary = "Return one equipment item by id.")
public EquipmentResponse getEquipment(@Parameter(description = "Equipment id") @PathVariable UUID equipmentId) {
return EquipmentResponse.from(equipmentService.getEquipment(equipmentId));
}

@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
@ResponseStatus(HttpStatus.CREATED)
@PreAuthorize("hasRole('ADMIN')")
@Operation(summary = "Create an equipment item.")
public EquipmentResponse createEquipment(@Valid @RequestBody EquipmentRequest request) {
return EquipmentResponse.from(equipmentService.createEquipment(
request.unitId(),
request.code(),
request.name(),
request.status()
));
}

@PutMapping(path = "/{equipmentId}", consumes = MediaType.APPLICATION_JSON_VALUE)
@PreAuthorize("hasRole('ADMIN')")
@Operation(summary = "Update an equipment item.")
public EquipmentResponse updateEquipment(@PathVariable UUID equipmentId, @Valid @RequestBody EquipmentRequest request) {
return EquipmentResponse.from(equipmentService.updateEquipment(
equipmentId,
request.unitId(),
request.code(),
request.name(),
request.status()
));
}
}