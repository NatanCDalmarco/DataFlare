package com.dataflare.reporting.api;

import com.dataflare.event.domain.EventStatus;
import com.dataflare.reporting.application.EventReportFilter;
import com.dataflare.reporting.application.EventReportService;
import com.dataflare.shared.api.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/reports/events")
@Tag(name = "Reports", description = "Projection-based reporting endpoints and exports for phase 1.")
@SecurityRequirement(name = "bearerAuth")
public class ReportController {

    private final EventReportService eventReportService;

    public ReportController(EventReportService eventReportService) {
        this.eventReportService = eventReportService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','AUDITOR')")
    @Operation(summary = "List event reports from the reporting read model with lifecycle and volume filters.")
    public PageResponse<EventReportResponse> listEventReports(
        @Parameter(description = "Occurred-at lower bound")
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
        @Parameter(description = "Occurred-at upper bound")
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
        @Parameter(description = "Operational unit id filter") @RequestParam(required = false) UUID unitId,
        @Parameter(description = "Equipment id filter") @RequestParam(required = false) UUID equipmentId,
        @Parameter(description = "Current lifecycle status filter") @RequestParam(required = false) EventStatus status,
        @Parameter(description = "Minimum burned volume filter") @RequestParam(required = false) BigDecimal minBurnedVolume,
        @Parameter(description = "Maximum burned volume filter") @RequestParam(required = false) BigDecimal maxBurnedVolume,
        @PageableDefault(size = 50, sort = "occurredAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return PageResponse.from(eventReportService.listReports(buildFilter(from, to, unitId, equipmentId, status, minBurnedVolume, maxBurnedVolume), pageable)
            .map(EventReportResponse::from));
    }

    @GetMapping(path = "/export.csv", produces = "text/csv")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','AUDITOR')")
    @Operation(summary = "Export filtered event reports as CSV.")
    public ResponseEntity<byte[]> exportCsv(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
        @RequestParam(required = false) UUID unitId,
        @RequestParam(required = false) UUID equipmentId,
        @RequestParam(required = false) EventStatus status,
        @RequestParam(required = false) BigDecimal minBurnedVolume,
        @RequestParam(required = false) BigDecimal maxBurnedVolume
    ) {
        byte[] content = eventReportService.exportCsv(buildFilter(from, to, unitId, equipmentId, status, minBurnedVolume, maxBurnedVolume));
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("dataflare-event-report.csv").build().toString())
            .contentType(MediaType.parseMediaType("text/csv"))
            .body(content);
    }

    @GetMapping(path = "/export.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','AUDITOR')")
    @Operation(summary = "Export filtered event reports as PDF.")
    public ResponseEntity<byte[]> exportPdf(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
        @RequestParam(required = false) UUID unitId,
        @RequestParam(required = false) UUID equipmentId,
        @RequestParam(required = false) EventStatus status,
        @RequestParam(required = false) BigDecimal minBurnedVolume,
        @RequestParam(required = false) BigDecimal maxBurnedVolume
    ) {
        byte[] content = eventReportService.exportPdf(buildFilter(from, to, unitId, equipmentId, status, minBurnedVolume, maxBurnedVolume));
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("dataflare-event-report.pdf").build().toString())
            .contentType(MediaType.APPLICATION_PDF)
            .body(content);
    }

    private EventReportFilter buildFilter(
        Instant from,
        Instant to,
        UUID unitId,
        UUID equipmentId,
        EventStatus status,
        BigDecimal minBurnedVolume,
        BigDecimal maxBurnedVolume
    ) {
        return new EventReportFilter(from, to, unitId, equipmentId, status, minBurnedVolume, maxBurnedVolume);
    }
}