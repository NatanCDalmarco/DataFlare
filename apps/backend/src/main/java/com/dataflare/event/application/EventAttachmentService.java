package com.dataflare.event.application;

import com.dataflare.event.domain.AttachmentObjectStorage;
import com.dataflare.event.domain.AttachmentRegistered;
import com.dataflare.event.domain.StoreAttachmentRequest;
import com.dataflare.event.infrastructure.EventAttachmentEntity;
import com.dataflare.event.infrastructure.EventAttachmentRepository;
import com.dataflare.event.infrastructure.FlaringEventEntity;
import com.dataflare.event.infrastructure.FlaringEventRepository;
import com.dataflare.identity.domain.AuthenticatedUser;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class EventAttachmentService {

    private final FlaringEventRepository flaringEventRepository;
    private final EventAttachmentRepository eventAttachmentRepository;
    private final AttachmentObjectStorage attachmentObjectStorage;
    private final EventAttachmentProperties attachmentProperties;
    private final ApplicationEventPublisher applicationEventPublisher;

    public EventAttachmentService(
        FlaringEventRepository flaringEventRepository,
        EventAttachmentRepository eventAttachmentRepository,
        AttachmentObjectStorage attachmentObjectStorage,
        EventAttachmentProperties attachmentProperties,
        ApplicationEventPublisher applicationEventPublisher
    ) {
        this.flaringEventRepository = flaringEventRepository;
        this.eventAttachmentRepository = eventAttachmentRepository;
        this.attachmentObjectStorage = attachmentObjectStorage;
        this.attachmentProperties = attachmentProperties;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional
    public EventAttachmentDetail registerAttachment(
        UUID eventId,
        AttachmentUploadCommand command,
        AuthenticatedUser authenticatedUser
    ) {
        FlaringEventEntity event = findEvent(eventId);
        assertEditable(event, "register attachment");

        String fileName = normalizeFileName(command.fileName());
        String extension = extractExtension(fileName);
        validateExtension(extension);
        validateContent(command);

        String normalizedFileName = fileName.toLowerCase(Locale.ROOT);
        int versionNumber = eventAttachmentRepository
            .findTopByEventIdAndNormalizedFileNameOrderByVersionNumberDesc(eventId, normalizedFileName)
            .map(existing -> existing.getVersionNumber() + 1)
            .orElse(1);

        UUID attachmentId = UUID.randomUUID();
        String objectKey = buildObjectKey(eventId, attachmentId, versionNumber, fileName);
        String contentType = normalizeContentType(command.contentType(), extension);

        attachmentObjectStorage.store(new StoreAttachmentRequest(objectKey, command.content(), contentType));

        EventAttachmentEntity entity = new EventAttachmentEntity();
        entity.setId(attachmentId);
        entity.setEventId(eventId);
        entity.setFileName(fileName);
        entity.setNormalizedFileName(normalizedFileName);
        entity.setFileExtension(extension);
        entity.setContentType(contentType);
        entity.setSizeBytes(command.sizeBytes());
        entity.setVersionNumber(versionNumber);
        entity.setObjectKey(objectKey);
        entity.setUploadedByUserId(authenticatedUser.userId());

        EventAttachmentEntity saved = eventAttachmentRepository.save(entity);
        applicationEventPublisher.publishEvent(new AttachmentRegistered(eventId, saved.getId(), authenticatedUser.userId(), Instant.now()));
        return toDetail(saved);
    }

    @Transactional(readOnly = true)
    public List<EventAttachmentDetail> listAttachments(UUID eventId) {
        findEvent(eventId);
        return eventAttachmentRepository.findAllByEventIdOrderByCreatedAtAsc(eventId).stream().map(this::toDetail).toList();
    }

    @Transactional(readOnly = true)
    public EventAttachmentDetail getAttachment(UUID eventId, UUID attachmentId) {
        findEvent(eventId);
        EventAttachmentEntity entity = eventAttachmentRepository.findByIdAndEventId(attachmentId, eventId)
            .orElseThrow(() -> new AttachmentNotFoundException(eventId, attachmentId));
        return toDetail(entity);
    }

    private FlaringEventEntity findEvent(UUID eventId) {
        return flaringEventRepository.findById(eventId)
            .orElseThrow(() -> new EventNotFoundException(eventId));
    }

    private void assertEditable(FlaringEventEntity event, String action) {
        if (event.getStatus() != com.dataflare.event.domain.EventStatus.DRAFT
            && event.getStatus() != com.dataflare.event.domain.EventStatus.SENT_BACK) {
            throw new EventStateConflictException(event.getId(), event.getStatus(), action);
        }
    }

    private void validateContent(AttachmentUploadCommand command) {
        if (command.content() == null || command.content().length == 0 || command.sizeBytes() <= 0) {
            throw new AttachmentValidationException("Attachment content must not be empty.");
        }
        if (command.sizeBytes() > attachmentProperties.getMaxFileSizeBytes()) {
            throw new AttachmentValidationException(
                "Attachment size exceeds the maximum allowed size of %d bytes.".formatted(attachmentProperties.getMaxFileSizeBytes())
            );
        }
    }

    private void validateExtension(String extension) {
        Set<String> allowedExtensions = attachmentProperties.getAllowedExtensions().stream()
            .map(value -> value.toLowerCase(Locale.ROOT))
            .collect(java.util.stream.Collectors.toUnmodifiableSet());
        if (!allowedExtensions.contains(extension)) {
            throw new AttachmentValidationException(
                "Attachment extension '.%s' is not allowed. Allowed extensions: %s."
                    .formatted(extension, String.join(", ", allowedExtensions))
            );
        }
    }

    private String normalizeFileName(String fileName) {
        String cleaned = StringUtils.cleanPath(fileName == null ? "" : fileName).trim();
        int lastSlash = Math.max(cleaned.lastIndexOf('/'), cleaned.lastIndexOf('\\'));
        if (lastSlash >= 0) {
            cleaned = cleaned.substring(lastSlash + 1);
        }
        if (cleaned.isBlank() || ".".equals(cleaned) || "..".equals(cleaned)) {
            throw new AttachmentValidationException("Attachment file name is required.");
        }
        return cleaned;
    }

    private String extractExtension(String fileName) {
        int separatorIndex = fileName.lastIndexOf('.');
        if (separatorIndex <= 0 || separatorIndex == fileName.length() - 1) {
            throw new AttachmentValidationException("Attachment file name must include one allowed extension.");
        }
        return fileName.substring(separatorIndex + 1).toLowerCase(Locale.ROOT);
    }

    private String normalizeContentType(String contentType, String extension) {
        if (contentType != null && !contentType.isBlank()) {
            return contentType;
        }
        return switch (extension) {
            case "pdf" -> MediaType.APPLICATION_PDF_VALUE;
            case "png" -> MediaType.IMAGE_PNG_VALUE;
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG_VALUE;
            case "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "csv" -> "text/csv";
            default -> MediaType.APPLICATION_OCTET_STREAM_VALUE;
        };
    }

    private String buildObjectKey(UUID eventId, UUID attachmentId, int versionNumber, String fileName) {
        String safeFileName = fileName.replaceAll("[^A-Za-z0-9._-]", "_");
        return "events/%s/attachments/%s/v%d/%s".formatted(eventId, attachmentId, versionNumber, safeFileName);
    }

    private EventAttachmentDetail toDetail(EventAttachmentEntity entity) {
        return new EventAttachmentDetail(
            entity.getId(),
            entity.getEventId(),
            entity.getFileName(),
            entity.getFileExtension(),
            entity.getContentType(),
            entity.getSizeBytes(),
            entity.getVersionNumber(),
            entity.getUploadedByUserId(),
            entity.getCreatedAt()
        );
    }
}