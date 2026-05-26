package com.dataflare.event.domain;

public record StoreAttachmentRequest(
    String objectKey,
    byte[] content,
    String contentType
) {
}