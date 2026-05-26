package com.dataflare.event.api;

import com.dataflare.event.application.EventAttachmentDetail;
import java.time.Instant;
import java.util.UUID;

public record EventAttachmentResponse(
    UUID id,
    UUID eventId,
    String fileName,
    String fileExtension,
    String contentType,
    long sizeBytes,
    int versionNumber,
    UUID uploadedByUserId,
    Instant createdAt
) {
    public static EventAttachmentResponse from(EventAttachmentDetail detail) {
        return new EventAttachmentResponse(
            detail.id(),
            detail.eventId(),
            detail.fileName(),
            detail.fileExtension(),
            detail.contentType(),
            detail.sizeBytes(),
            detail.versionNumber(),
            detail.uploadedByUserId(),
            detail.createdAt()
        );
    }
}