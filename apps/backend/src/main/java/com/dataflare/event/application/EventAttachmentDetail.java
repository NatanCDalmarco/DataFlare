package com.dataflare.event.application;

import java.time.Instant;
import java.util.UUID;

public record EventAttachmentDetail(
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
}