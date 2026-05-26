package com.dataflare.event.api;

import com.dataflare.event.application.EventAttachmentService;
import com.dataflare.event.application.FlaringEventService;
import com.dataflare.identity.domain.AuthenticatedUser;
import com.dataflare.shared.api.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(path = "/api/v1/events", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Events", description = "Flaring event registration endpoints.")
@SecurityRequirement(name = "bearerAuth")
public class FlaringEventController {

    private final FlaringEventService flaringEventService;
    private final EventAttachmentService eventAttachmentService;

    public FlaringEventController(
        FlaringEventService flaringEventService,
        EventAttachmentService eventAttachmentService
    ) {
        this.flaringEventService = flaringEventService;
        this.eventAttachmentService = eventAttachmentService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "Create a new draft flaring event.")
    public FlaringEventResponse createEvent(
        @Valid @RequestBody FlaringEventRequest request,
        @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return FlaringEventResponse.from(flaringEventService.createEvent(request.toCommand(), authenticatedUser));
    }

    @PutMapping(path = "/{eventId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "Update a draft flaring event.")
    public FlaringEventResponse updateEvent(
        @Parameter(description = "Event id") @PathVariable UUID eventId,
        @Valid @RequestBody FlaringEventRequest request,
        @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return FlaringEventResponse.from(flaringEventService.updateEvent(eventId, request.toCommand(), authenticatedUser));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "List flaring events with optional status, unit, and text filters.")
    public PageResponse<FlaringEventResponse> listEvents(
        @RequestParam(required = false) com.dataflare.event.domain.EventStatus status,
        @RequestParam(required = false) UUID unitId,
        @RequestParam(required = false) String search,
        @PageableDefault(size = 20, sort = "occurredAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return PageResponse.from(flaringEventService.listEvents(status, unitId, search, pageable).map(FlaringEventResponse::from));
    }

    @GetMapping("/{eventId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "Return one flaring event by id.")
    public FlaringEventResponse getEvent(@Parameter(description = "Event id") @PathVariable UUID eventId) {
        return FlaringEventResponse.from(flaringEventService.getEvent(eventId));
    }

    @PostMapping("/{eventId}/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "Submit a draft flaring event for the later workflow stage.")
    public FlaringEventResponse submitEvent(
        @Parameter(description = "Event id") @PathVariable UUID eventId,
        @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        return FlaringEventResponse.from(flaringEventService.submitEvent(eventId, authenticatedUser));
    }

    @PostMapping(path = "/{eventId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "Upload attachment evidence for a draft event.")
    public EventAttachmentResponse uploadAttachment(
        @Parameter(description = "Event id") @PathVariable UUID eventId,
        @RequestPart("file") MultipartFile file,
        @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) throws IOException {
        return EventAttachmentResponse.from(eventAttachmentService.registerAttachment(
            eventId,
            AttachmentUploadRequest.from(file).toCommand(),
            authenticatedUser
        ));
    }

    @GetMapping("/{eventId}/attachments")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "List metadata for attachments registered on one event.")
    public List<EventAttachmentResponse> listAttachments(@PathVariable UUID eventId) {
        return eventAttachmentService.listAttachments(eventId).stream().map(EventAttachmentResponse::from).toList();
    }

    @GetMapping("/{eventId}/attachments/{attachmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    @Operation(summary = "Return metadata for one attachment registered on one event.")
    public EventAttachmentResponse getAttachment(
        @PathVariable UUID eventId,
        @PathVariable UUID attachmentId
    ) {
        return EventAttachmentResponse.from(eventAttachmentService.getAttachment(eventId, attachmentId));
    }
}