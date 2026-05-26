package com.dataflare.event.application;

import com.dataflare.catalog.application.CatalogReferenceFacade;
import com.dataflare.catalog.application.EquipmentSummary;
import com.dataflare.catalog.application.OperationalUnitSummary;
import com.dataflare.catalog.application.ReasonSummary;
import com.dataflare.event.domain.EventCreated;
import com.dataflare.event.domain.EventStatus;
import com.dataflare.event.domain.EventSubmitted;
import com.dataflare.event.domain.EventUpdated;
import com.dataflare.event.infrastructure.FlaringEventEntity;
import com.dataflare.event.infrastructure.FlaringEventRepository;
import com.dataflare.identity.domain.AuthenticatedUser;
import com.dataflare.workflow.application.WorkflowSubmissionFacade;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FlaringEventService {

    private final FlaringEventRepository flaringEventRepository;
    private final CatalogReferenceFacade catalogReferenceFacade;
    private final WorkflowSubmissionFacade workflowSubmissionFacade;
    private final ApplicationEventPublisher applicationEventPublisher;

    public FlaringEventService(
        FlaringEventRepository flaringEventRepository,
        CatalogReferenceFacade catalogReferenceFacade,
        WorkflowSubmissionFacade workflowSubmissionFacade,
        ApplicationEventPublisher applicationEventPublisher
    ) {
        this.flaringEventRepository = flaringEventRepository;
        this.catalogReferenceFacade = catalogReferenceFacade;
        this.workflowSubmissionFacade = workflowSubmissionFacade;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional
    public FlaringEventDetail createEvent(FlaringEventCommand command, AuthenticatedUser authenticatedUser) {
        ValidatedReferences references = validateActiveReferences(command.unitId(), command.equipmentId(), command.reasonId());

        FlaringEventEntity entity = new FlaringEventEntity();
        entity.setUnitId(command.unitId());
        entity.setEquipmentId(command.equipmentId());
        entity.setReasonId(command.reasonId());
        entity.setOccurredAt(command.occurredAt());
        entity.setBurnedVolume(normalizeBurnedVolume(command.burnedVolume()));
        entity.setDescription(normalizeDescription(command.description()));
        entity.setStatus(EventStatus.DRAFT);
        entity.setCreatedByUserId(authenticatedUser.userId());
        entity.setUpdatedByUserId(authenticatedUser.userId());

        FlaringEventEntity saved = flaringEventRepository.save(entity);
        applicationEventPublisher.publishEvent(new EventCreated(saved.getId(), authenticatedUser.userId(), Instant.now()));
        return toDetail(saved, references.unit(), references.equipment(), references.reason());
    }

    @Transactional
    public FlaringEventDetail updateEvent(UUID eventId, FlaringEventCommand command, AuthenticatedUser authenticatedUser) {
        FlaringEventEntity entity = findEntity(eventId);
        assertEditable(entity, "update");

        ValidatedReferences references = validateActiveReferences(command.unitId(), command.equipmentId(), command.reasonId());
        entity.setUnitId(command.unitId());
        entity.setEquipmentId(command.equipmentId());
        entity.setReasonId(command.reasonId());
        entity.setOccurredAt(command.occurredAt());
        entity.setBurnedVolume(normalizeBurnedVolume(command.burnedVolume()));
        entity.setDescription(normalizeDescription(command.description()));
        entity.setUpdatedByUserId(authenticatedUser.userId());

        FlaringEventEntity saved = flaringEventRepository.save(entity);
        applicationEventPublisher.publishEvent(new EventUpdated(saved.getId(), authenticatedUser.userId(), Instant.now()));
        return toDetail(saved, references.unit(), references.equipment(), references.reason());
    }

    @Transactional(readOnly = true)
    public Page<FlaringEventDetail> listEvents(EventStatus status, UUID unitId, String search, Pageable pageable) {
        return flaringEventRepository.findAll(withFilters(status, unitId, search), pageable)
            .map(entity -> toDetail(
                entity,
                catalogReferenceFacade.getOperationalUnit(entity.getUnitId()),
                catalogReferenceFacade.getEquipment(entity.getEquipmentId()),
                catalogReferenceFacade.getReason(entity.getReasonId())
            ));
    }

    @Transactional(readOnly = true)
    public FlaringEventDetail getEvent(UUID eventId) {
        FlaringEventEntity entity = findEntity(eventId);
        OperationalUnitSummary unit = catalogReferenceFacade.getOperationalUnit(entity.getUnitId());
        EquipmentSummary equipment = catalogReferenceFacade.getEquipment(entity.getEquipmentId());
        ReasonSummary reason = catalogReferenceFacade.getReason(entity.getReasonId());
        return toDetail(entity, unit, equipment, reason);
    }

    @Transactional
    public FlaringEventDetail submitEvent(UUID eventId, AuthenticatedUser authenticatedUser) {
        FlaringEventEntity entity = findEntity(eventId);
        assertSubmittable(entity, "submit");

        OperationalUnitSummary unit = catalogReferenceFacade.requireActiveOperationalUnit(entity.getUnitId());
        EquipmentSummary equipment = catalogReferenceFacade.requireActiveEquipment(entity.getEquipmentId());
        ReasonSummary reason = catalogReferenceFacade.requireActiveReason(entity.getReasonId());
        ensureEquipmentBelongsToUnit(unit.id(), equipment);

        Instant submittedAt = Instant.now();
        entity.setStatus(EventStatus.SUBMITTED);
        entity.setUpdatedByUserId(authenticatedUser.userId());
        entity.setSubmittedByUserId(authenticatedUser.userId());
        entity.setSubmittedAt(submittedAt);

        FlaringEventEntity saved = flaringEventRepository.save(entity);
        workflowSubmissionFacade.synchronizeSubmission(saved.getId(), authenticatedUser.userId(), submittedAt);
        applicationEventPublisher.publishEvent(new EventSubmitted(saved.getId(), authenticatedUser.userId(), submittedAt));
        return toDetail(saved, unit, equipment, reason);
    }

    private FlaringEventEntity findEntity(UUID eventId) {
        return flaringEventRepository.findById(eventId)
            .orElseThrow(() -> new EventNotFoundException(eventId));
    }

    private ValidatedReferences validateActiveReferences(UUID unitId, UUID equipmentId, UUID reasonId) {
        OperationalUnitSummary unit = catalogReferenceFacade.requireActiveOperationalUnit(unitId);
        EquipmentSummary equipment = catalogReferenceFacade.requireActiveEquipment(equipmentId);
        ReasonSummary reason = catalogReferenceFacade.requireActiveReason(reasonId);
        ensureEquipmentBelongsToUnit(unitId, equipment);
        return new ValidatedReferences(unit, equipment, reason);
    }

    private void ensureEquipmentBelongsToUnit(UUID unitId, EquipmentSummary equipment) {
        if (!equipment.unitId().equals(unitId)) {
            throw new EventReferenceMismatchException(unitId, equipment.id());
        }
    }

    private void assertEditable(FlaringEventEntity entity, String action) {
        if (entity.getStatus() != EventStatus.DRAFT && entity.getStatus() != EventStatus.SENT_BACK) {
            throw new EventStateConflictException(entity.getId(), entity.getStatus(), action);
        }
    }

    private void assertSubmittable(FlaringEventEntity entity, String action) {
        if (entity.getStatus() != EventStatus.DRAFT && entity.getStatus() != EventStatus.SENT_BACK) {
            throw new EventStateConflictException(entity.getId(), entity.getStatus(), action);
        }
    }

    private BigDecimal normalizeBurnedVolume(BigDecimal burnedVolume) {
        return burnedVolume.stripTrailingZeros();
    }

    private Specification<FlaringEventEntity> withFilters(EventStatus status, UUID unitId, String search) {
        return (root, query, criteriaBuilder) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();

            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            if (unitId != null) {
                predicates.add(criteriaBuilder.equal(root.get("unitId"), unitId));
            }

            if (search != null && !search.isBlank()) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("description")),
                    "%" + search.trim().toLowerCase(Locale.ROOT) + "%"
                ));
            }

            return criteriaBuilder.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
    }

    private String normalizeDescription(String description) {
        return description.trim();
    }

    private FlaringEventDetail toDetail(
        FlaringEventEntity entity,
        OperationalUnitSummary unit,
        EquipmentSummary equipment,
        ReasonSummary reason
    ) {
        return new FlaringEventDetail(
            entity.getId(),
            unit.id(),
            unit.code(),
            unit.name(),
            equipment.id(),
            equipment.code(),
            equipment.name(),
            reason.id(),
            reason.code(),
            reason.name(),
            entity.getOccurredAt(),
            entity.getBurnedVolume(),
            entity.getDescription(),
            entity.getStatus(),
            entity.getCreatedByUserId(),
            entity.getUpdatedByUserId(),
            entity.getSubmittedByUserId(),
            entity.getSubmittedAt(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    private record ValidatedReferences(
        OperationalUnitSummary unit,
        EquipmentSummary equipment,
        ReasonSummary reason
    ) {
    }
}