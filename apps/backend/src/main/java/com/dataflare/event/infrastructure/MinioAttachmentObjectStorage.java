package com.dataflare.event.infrastructure;

import com.dataflare.event.application.AttachmentStorageException;
import com.dataflare.event.application.EventAttachmentProperties;
import com.dataflare.event.domain.AttachmentObjectStorage;
import com.dataflare.event.domain.StoreAttachmentRequest;
import com.dataflare.event.domain.StoredAttachmentObject;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import java.io.ByteArrayInputStream;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class MinioAttachmentObjectStorage implements AttachmentObjectStorage {

    private final MinioClient minioClient;
    private final EventAttachmentProperties attachmentProperties;
    private volatile boolean bucketEnsured;

    public MinioAttachmentObjectStorage(EventAttachmentProperties attachmentProperties) {
        this.attachmentProperties = attachmentProperties;
        this.minioClient = MinioClient.builder()
            .endpoint(attachmentProperties.getStorage().getEndpoint())
            .credentials(
                attachmentProperties.getStorage().getAccessKey(),
                attachmentProperties.getStorage().getSecretKey()
            )
            .build();
    }

    @Override
    public StoredAttachmentObject store(StoreAttachmentRequest request) {
        try {
            ensureBucketExists();
            try (ByteArrayInputStream inputStream = new ByteArrayInputStream(request.content())) {
                minioClient.putObject(PutObjectArgs.builder()
                    .bucket(attachmentProperties.getStorage().getBucket())
                    .object(request.objectKey())
                    .stream(inputStream, request.content().length, -1)
                    .contentType(request.contentType())
                    .build());
            }
            return new StoredAttachmentObject(request.objectKey());
        }
        catch (AttachmentStorageException exception) {
            throw exception;
        }
        catch (Exception exception) {
            throw new AttachmentStorageException("Failed to store attachment content.", exception);
        }
    }

    private synchronized void ensureBucketExists() {
        if (bucketEnsured) {
            return;
        }
        try {
            String bucket = attachmentProperties.getStorage().getBucket();
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!exists) {
                if (!attachmentProperties.getStorage().isAutoCreateBucket()) {
                    throw new AttachmentStorageException("Attachment bucket '%s' does not exist.".formatted(bucket));
                }
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
            bucketEnsured = true;
        }
        catch (AttachmentStorageException exception) {
            throw exception;
        }
        catch (Exception exception) {
            throw new AttachmentStorageException("Failed to initialize attachment bucket.", exception);
        }
    }
}