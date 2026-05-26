package com.dataflare.reporting.application;

import com.dataflare.reporting.infrastructure.EventReportEntity;
import com.dataflare.reporting.infrastructure.EventReportRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class WorkflowInboxReportingFacade {

    private final EventReportRepository eventReportRepository;

    public WorkflowInboxReportingFacade(EventReportRepository eventReportRepository) {
        this.eventReportRepository = eventReportRepository;
    }

    @Transactional(readOnly = true)
    public Page<WorkflowInboxItemView> listInbox(WorkflowInboxFilter filter, Pageable pageable) {
        return eventReportRepository.findAll(withFilters(filter), pageable).map(this::toView);
    }

    private Specification<EventReportEntity> withFilters(WorkflowInboxFilter filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter.statuses() != null && !filter.statuses().isEmpty()) {
                predicates.add(root.get("workflowStatus").in(filter.statuses()));
            }
            if (filter.unitId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("unitId"), filter.unitId()));
            }
            String normalizedSearch = filter.search() == null ? null : filter.search().trim().toLowerCase();
            if (normalizedSearch != null && !normalizedSearch.isBlank()) {
                String pattern = "%" + normalizedSearch + "%";
                predicates.add(criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("unitCode")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("unitName")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("equipmentCode")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("equipmentName")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("reasonCode")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("reasonName")), pattern)
                ));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private WorkflowInboxItemView toView(EventReportEntity entity) {
        return new WorkflowInboxItemView(
            entity.getEventId(),
            entity.getWorkflowId(),
            entity.getUnitId(),
            entity.getUnitCode(),
            entity.getUnitName(),
            entity.getEquipmentId(),
            entity.getEquipmentCode(),
            entity.getEquipmentName(),
            entity.getReasonId(),
            entity.getReasonCode(),
            entity.getReasonName(),
            entity.getOccurredAt(),
            entity.getBurnedVolume(),
            entity.getDescription(),
            entity.getEventStatus(),
            entity.getWorkflowStatus(),
            entity.getSubmissionCount(),
            entity.getAttachmentCount(),
            entity.getSubmittedAt(),
            entity.getLastWorkflowActionAt(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}