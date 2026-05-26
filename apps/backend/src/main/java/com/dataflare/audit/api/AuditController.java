package com.dataflare.audit.api;

import com.dataflare.audit.application.AuditRecordService;
import com.dataflare.audit.domain.AuditActionType;
import com.dataflare.audit.domain.AuditAggregateType;
import com.dataflare.audit.domain.AuditSourceModule;
import com.dataflare.shared.api.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/audit", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Audit", description = "Audit trail query endpoints for phase 1 compliance review.")
@SecurityRequirement(name = "bearerAuth")
public class AuditController {

    private final AuditRecordService auditRecordService;

    public AuditController(AuditRecordService auditRecordService) {
        this.auditRecordService = auditRecordService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
    @Operation(summary = "List audit records with aggregate, actor, and time-window filters.")
    public PageResponse<AuditRecordResponse> listAuditRecords(
        @Parameter(description = "Aggregate type filter") @RequestParam(required = false) AuditAggregateType aggregateType,
        @Parameter(description = "Aggregate id filter") @RequestParam(required = false) UUID aggregateId,
        @Parameter(description = "Actor user id filter") @RequestParam(required = false) UUID actorUserId,
        @Parameter(description = "Occurred-at lower bound")
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
        @Parameter(description = "Occurred-at upper bound")
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
        @Parameter(description = "Source module filter") @RequestParam(required = false) AuditSourceModule sourceModule,
        @Parameter(description = "Action type filter") @RequestParam(required = false) AuditActionType actionType,
        @PageableDefault(size = 50, sort = "occurredAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return PageResponse.from(auditRecordService
            .listRecords(aggregateType, aggregateId, actorUserId, from, to, sourceModule, actionType, pageable)
            .map(AuditRecordResponse::from));
    }
}
