package com.dataflare.event.application;

import java.util.UUID;

public class AttachmentNotFoundException extends RuntimeException {

    public AttachmentNotFoundException(UUID eventId, UUID attachmentId) {
        super("Attachment '%s' was not found for event '%s'.".formatted(attachmentId, eventId));
    }
}