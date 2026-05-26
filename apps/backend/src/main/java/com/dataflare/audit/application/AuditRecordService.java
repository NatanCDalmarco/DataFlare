package com.dataflare.audit.application;

import com.dataflare.audit.domain.AuditActionType;
import com.dataflare.audit.domain.AuditAggregateType;
import com.dataflare.audit.domain.AuditSourceModule;
import com.dataflare.audit.infrastructure.AuditRecordEntity;
import com.dataflare.audit.infrastructure.AuditRecordRepository;
import com.dataflare.identity.application.IdentityUserFacade;
import com.dataflare.identity.application.UserAccountSummary;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditRecordService {

    private final AuditRecordRepository auditRecordRepository;
    private final IdentityUserFacade identityUserFacade;
    private final ObjectMapper objectMapper;

    public AuditRecordService(
        AuditRecordRepository auditRecordRepository,
        IdentityUserFacade identityUserFacade,
        ObjectMapper objectMapper
    ) {
        this.auditRecordRepository = auditRecordRepository;
        this.identityUserFacade = identityUserFacade;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void record(
        AuditSourceModule sourceModule,
        AuditActionType actionType,
        AuditAggregateType aggregateType,
        UUID aggregateId,
        UUID actorUserId,
        Instant occurredAt,
        Object payload
    ) {
        AuditRecordEntity entity = new AuditRecordEntity();
        entity.setSourceModule(sourceModule);
        entity.setActionType(actionType);
        entity.setAggregateType(aggregateType);
        entity.setAggregateId(aggregateId);
        entity.setActorUserId(actorUserId);
        entity.setCorrelationId(MDC.get("correlationId"));
        entity.setOccurredAt(occurredAt);
        entity.setPayloadJson(writePayload(payload));

        if (actorUserId != null) {
            UserAccountSummary actor = identityUserFacade.getUserSummary(actorUserId);
            entity.setActorDisplayName(actor.displayName());
            entity.setActorEmail(actor.email());
        }

        auditRecordRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public Page<AuditRecordView> listRecords(
        AuditAggregateType aggregateType,
        UUID aggregateId,
        UUID actorUserId,
        Instant from,
        Instant to,
        AuditSourceModule sourceModule,
        AuditActionType actionType,
        Pageable pageable
    ) {
        validateWindow(from, to);
        return auditRecordRepository.findAll(withFilters(aggregateType, aggregateId, actorUserId, from, to, sourceModule, actionType), pageable)
            .map(this::toView);
    }

    private void validateWindow(Instant from, Instant to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new AuditQueryValidationException("The 'from' timestamp must be earlier than or equal to the 'to' timestamp.");
        }
    }

    private Specification<AuditRecordEntity> withFilters(
        AuditAggregateType aggregateType,
        UUID aggregateId,
        UUID actorUserId,
        Instant from,
        Instant to,
        AuditSourceModule sourceModule,
        AuditActionType actionType
    ) {
        return (root, query, criteriaBuilder) -> {
            var predicates = new ArrayList<jakarta.persistence.criteria.Predicate>();
            if (aggregateType != null) {
                predicates.add(criteriaBuilder.equal(root.get("aggregateType"), aggregateType));
            }
            if (aggregateId != null) {
                predicates.add(criteriaBuilder.equal(root.get("aggregateId"), aggregateId));
            }
            if (actorUserId != null) {
                predicates.add(criteriaBuilder.equal(root.get("actorUserId"), actorUserId));
            }
            if (from != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("occurredAt"), from));
            }
            if (to != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("occurredAt"), to));
            }
            if (sourceModule != null) {
                predicates.add(criteriaBuilder.equal(root.get("sourceModule"), sourceModule));
            }
            if (actionType != null) {
                predicates.add(criteriaBuilder.equal(root.get("actionType"), actionType));
            }
            return criteriaBuilder.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
    }

    private AuditRecordView toView(AuditRecordEntity entity) {
        return new AuditRecordView(
            entity.getId(),
            entity.getSourceModule(),
            entity.getActionType(),
            entity.getAggregateType(),
            entity.getAggregateId(),
            entity.getActorUserId(),
            entity.getActorDisplayName(),
            entity.getActorEmail(),
            entity.getCorrelationId(),
            readPayload(entity.getPayloadJson()),
            entity.getOccurredAt(),
            entity.getRecordedAt()
        );
    }

    private String writePayload(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        }
        catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize audit payload.", exception);
        }
    }

    private JsonNode readPayload(String payloadJson) {
        try {
            return objectMapper.readTree(payloadJson);
        }
        catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to deserialize audit payload.", exception);
        }
    }
}
