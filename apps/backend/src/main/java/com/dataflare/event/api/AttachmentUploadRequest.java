package com.dataflare.event.api;

import com.dataflare.event.application.AttachmentUploadCommand;
import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;

public record AttachmentUploadRequest(
    String fileName,
    String contentType,
    long sizeBytes,
    byte[] content
) {
    public static AttachmentUploadRequest from(MultipartFile file) throws IOException {
        return new AttachmentUploadRequest(
            file.getOriginalFilename(),
            file.getContentType(),
            file.getSize(),
            file.getBytes()
        );
    }

    public AttachmentUploadCommand toCommand() {
        return new AttachmentUploadCommand(fileName, contentType, sizeBytes, content);
    }
}