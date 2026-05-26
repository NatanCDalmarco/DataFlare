package com.dataflare.event.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventAttachmentRepository extends JpaRepository<EventAttachmentEntity, UUID> {

    List<EventAttachmentEntity> findAllByEventIdOrderByCreatedAtAsc(UUID eventId);

    Optional<EventAttachmentEntity> findByIdAndEventId(UUID attachmentId, UUID eventId);

    Optional<EventAttachmentEntity> findTopByEventIdAndNormalizedFileNameOrderByVersionNumberDesc(
        UUID eventId,
        String normalizedFileName
    );
}