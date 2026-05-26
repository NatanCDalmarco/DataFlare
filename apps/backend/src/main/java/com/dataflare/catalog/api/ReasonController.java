package com.dataflare.catalog.api;

import com.dataflare.catalog.application.ReasonCatalogService;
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
@RequestMapping(path = "/api/v1/catalog/reasons", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Catalog Reasons", description = "Reason catalog administration endpoints.")
@SecurityRequirement(name = "bearerAuth")
public class ReasonController {

private final ReasonCatalogService reasonCatalogService;

public ReasonController(ReasonCatalogService reasonCatalogService) {
this.reasonCatalogService = reasonCatalogService;
}

@GetMapping
@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'SUPERVISOR', 'MANAGER', 'AUDITOR')")
@Operation(summary = "List reasons with optional filters.")
public PageResponse<ReasonResponse> listReasons(
@RequestParam(required = false) CatalogStatus status,
@RequestParam(required = false) String search,
@PageableDefault(size = 20) Pageable pageable
) {
return PageResponse.from(reasonCatalogService.listReasons(status, search, pageable).map(ReasonResponse::from));
}

@GetMapping("/{reasonId}")
@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'SUPERVISOR', 'MANAGER', 'AUDITOR')")
@Operation(summary = "Return one reason item by id.")
public ReasonResponse getReason(@Parameter(description = "Reason id") @PathVariable UUID reasonId) {
return ReasonResponse.from(reasonCatalogService.getReason(reasonId));
}

@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
@ResponseStatus(HttpStatus.CREATED)
@PreAuthorize("hasRole('ADMIN')")
@Operation(summary = "Create a reason catalog item.")
public ReasonResponse createReason(@Valid @RequestBody ReasonRequest request) {
return ReasonResponse.from(reasonCatalogService.createReason(
request.code(),
request.name(),
request.description(),
request.status()
));
}

@PutMapping(path = "/{reasonId}", consumes = MediaType.APPLICATION_JSON_VALUE)
@PreAuthorize("hasRole('ADMIN')")
@Operation(summary = "Update a reason catalog item.")
public ReasonResponse updateReason(@PathVariable UUID reasonId, @Valid @RequestBody ReasonRequest request) {
return ReasonResponse.from(reasonCatalogService.updateReason(
reasonId,
request.code(),
request.name(),
request.description(),
request.status()
));
}
}