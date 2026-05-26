package com.dataflare.event.application;

public record AttachmentUploadCommand(
    String fileName,
    String contentType,
    long sizeBytes,
    byte[] content
) {
}