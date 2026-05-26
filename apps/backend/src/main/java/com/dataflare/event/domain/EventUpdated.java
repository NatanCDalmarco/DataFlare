package com.dataflare.event.domain;

import java.time.Instant;
import java.util.UUID;

public record EventUpdated(
    UUID eventId,
    UUID actorUserId,
    Instant occurredOn
) {
}