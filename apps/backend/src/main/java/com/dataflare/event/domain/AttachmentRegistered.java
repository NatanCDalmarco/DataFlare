package com.dataflare.event.domain;

import java.time.Instant;
import java.util.UUID;

public record AttachmentRegistered(
    UUID eventId,
    UUID attachmentId,
    UUID actorUserId,
    Instant occurredOn
) {
}