package com.dataflare.workflow.api;

import com.dataflare.identity.domain.AuthenticatedUser;
import com.dataflare.shared.api.PageResponse;
import com.dataflare.workflow.application.WorkflowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/workflows", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Workflows", description = "Workflow review lifecycle endpoints for submitted events.")
@SecurityRequirement(name = "bearerAuth")
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR', 'MANAGER')")
    @Operation(summary = "List workflow inbox items with optional queue filters.")
    public PageResponse<WorkflowInboxResponse> listInbox(
        @Parameter(description = "Workflow status filter. Repeat the parameter to include multiple statuses.")
        @RequestParam(name = "status", required = false) List<com.dataflare.workflow.domain.WorkflowStatus> statuses,
        @Parameter(description = "Operational unit id filter") @RequestParam(required = false) UUID unitId,
        @Parameter(description = "Free-text search across unit, equipment, reason, and description")
        @RequestParam(required = false) String search,
        @PageableDefault(size = 20, sort = "lastWorkflowActionAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return PageResponse.from(workflowService.listInbox(statuses, unitId, search, pageable).map(WorkflowInboxResponse::from));
    }

    @GetMapping("/{eventId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'SUPERVISOR', 'MANAGER', 'AUDITOR')")
    @Operation(summary = "Return the workflow state and decision history for one event.")
    public WorkflowResponse getWorkflow(@Parameter(description = "Event id") @PathVariable UUID eventId) {
        return WorkflowResponse.from(workflowService.getWorkflow(eventId));
    }

    @PostMapping(path = "/{eventId}/review", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'MANAGER')")
    @Operation(summary = "Move a submitted event into review.")
    public WorkflowResponse startReview(
        @PathVariable UUID eventId,
        @Valid @RequestBody WorkflowActionRequest request,
        @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return WorkflowResponse.from(workflowService.startReview(eventId, request.toCommand(), authenticatedUser));
    }

    @PostMapping(path = "/{eventId}/send-back", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('SUPERVISOR')")
    @Operation(summary = "Send an event back to the operator for correction.")
    public WorkflowResponse sendBack(
        @PathVariable UUID eventId,
        @Valid @RequestBody WorkflowActionRequest request,
        @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return WorkflowResponse.from(workflowService.sendBack(eventId, request.toCommand(), authenticatedUser));
    }

    @PostMapping(path = "/{eventId}/approve", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Approve an event after review.")
    public WorkflowResponse approve(
        @PathVariable UUID eventId,
        @Valid @RequestBody WorkflowActionRequest request,
        @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return WorkflowResponse.from(workflowService.approve(eventId, request.toCommand(), authenticatedUser));
    }

    @PostMapping(path = "/{eventId}/reject", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Reject an event after review.")
    public WorkflowResponse reject(
        @PathVariable UUID eventId,
        @Valid @RequestBody WorkflowActionRequest request,
        @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return WorkflowResponse.from(workflowService.reject(eventId, request.toCommand(), authenticatedUser));
    }
}