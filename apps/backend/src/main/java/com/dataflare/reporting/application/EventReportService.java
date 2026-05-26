package com.dataflare.reporting.application;

import com.dataflare.event.application.EventReportingFacade;
import com.dataflare.event.application.FlaringEventDetail;
import com.dataflare.event.domain.EventStatus;
import com.dataflare.reporting.infrastructure.EventReportEntity;
import com.dataflare.reporting.infrastructure.EventReportRepository;
import com.dataflare.workflow.application.WorkflowDetail;
import com.dataflare.workflow.application.WorkflowReportingFacade;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventReportService {

    private final EventReportRepository eventReportRepository;
    private final EventReportingFacade eventReportingFacade;
    private final WorkflowReportingFacade workflowReportingFacade;
    private final ReportCsvExporter reportCsvExporter;
    private final ReportPdfExporter reportPdfExporter;

    public EventReportService(
        EventReportRepository eventReportRepository,
        EventReportingFacade eventReportingFacade,
        WorkflowReportingFacade workflowReportingFacade,
        ReportCsvExporter reportCsvExporter,
        ReportPdfExporter reportPdfExporter
    ) {
        this.eventReportRepository = eventReportRepository;
        this.eventReportingFacade = eventReportingFacade;
        this.workflowReportingFacade = workflowReportingFacade;
        this.reportCsvExporter = reportCsvExporter;
        this.reportPdfExporter = reportPdfExporter;
    }

    @Transactional(readOnly = true)
    public Page<EventReportView> listReports(EventReportFilter filter, Pageable pageable) {
        validateFilter(filter);
        return eventReportRepository.findAll(withFilters(filter), pageable).map(this::toView);
    }

    @Transactional(readOnly = true)
    public byte[] exportCsv(EventReportFilter filter) {
        validateFilter(filter);
        return reportCsvExporter.export(loadFilteredViews(filter));
    }

    @Transactional(readOnly = true)
    public byte[] exportPdf(EventReportFilter filter) {
        validateFilter(filter);
        return reportPdfExporter.export(loadFilteredViews(filter));
    }

    @Transactional
    public void synchronizeEvent(UUID eventId) {
        FlaringEventDetail event = eventReportingFacade.getEvent(eventId);
        Optional<WorkflowDetail> workflow = workflowReportingFacade.findWorkflow(eventId);
        int attachmentCount = eventReportingFacade.getAttachmentCount(eventId);

        EventReportEntity entity = eventReportRepository.findById(eventId).orElseGet(EventReportEntity::new);
        applyEvent(entity, event);
        applyWorkflow(entity, workflow);
        entity.setAttachmentCount(attachmentCount);
        eventReportRepository.save(entity);
    }

    @Transactional
    public void synchronizeAttachment(UUID eventId) {
        EventReportEntity entity = eventReportRepository.findById(eventId).orElse(null);
        if (entity == null) {
            synchronizeEvent(eventId);
            return;
        }
        entity.setAttachmentCount(eventReportingFacade.getAttachmentCount(eventId));
        eventReportRepository.save(entity);
    }

    @Transactional
    public void synchronizeWorkflow(UUID eventId) {
        synchronizeEvent(eventId);
    }

    private List<EventReportView> loadFilteredViews(EventReportFilter filter) {
        return eventReportRepository.findAll(withFilters(filter), Sort.by(Sort.Direction.DESC, "occurredAt"))
            .stream()
            .map(this::toView)
            .toList();
    }

    private void validateFilter(EventReportFilter filter) {
        Instant from = filter.from();
        Instant to = filter.to();
        if (from != null && to != null && from.isAfter(to)) {
            throw new ReportingQueryValidationException("The report 'from' timestamp must be before or equal to 'to'.");
        }
        BigDecimal minBurnedVolume = filter.minBurnedVolume();
        BigDecimal maxBurnedVolume = filter.maxBurnedVolume();
        if (minBurnedVolume != null && maxBurnedVolume != null && minBurnedVolume.compareTo(maxBurnedVolume) > 0) {
            throw new ReportingQueryValidationException("The minimum burned volume must be less than or equal to the maximum burned volume.");
        }
    }

    private Specification<EventReportEntity> withFilters(EventReportFilter filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter.from() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("occurredAt"), filter.from()));
            }
            if (filter.to() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("occurredAt"), filter.to()));
            }
            if (filter.unitId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("unitId"), filter.unitId()));
            }
            if (filter.equipmentId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("equipmentId"), filter.equipmentId()));
            }
            if (filter.status() != null) {
                predicates.add(criteriaBuilder.equal(root.get("eventStatus"), filter.status()));
            }
            if (filter.minBurnedVolume() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("burnedVolume"), filter.minBurnedVolume()));
            }
            if (filter.maxBurnedVolume() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("burnedVolume"), filter.maxBurnedVolume()));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private void applyEvent(EventReportEntity entity, FlaringEventDetail event) {
        entity.setEventId(event.id());
        entity.setUnitId(event.unitId());
        entity.setUnitCode(event.unitCode());
        entity.setUnitName(event.unitName());
        entity.setEquipmentId(event.equipmentId());
        entity.setEquipmentCode(event.equipmentCode());
        entity.setEquipmentName(event.equipmentName());
        entity.setReasonId(event.reasonId());
        entity.setReasonCode(event.reasonCode());
        entity.setReasonName(event.reasonName());
        entity.setOccurredAt(event.occurredAt());
        entity.setBurnedVolume(event.burnedVolume());
        entity.setDescription(event.description());
        entity.setEventStatus(event.status());
        entity.setSubmittedAt(event.submittedAt());
        if (entity.getSubmissionCount() == 0 && event.status() == EventStatus.DRAFT) {
            entity.setSubmissionCount(0);
        }
    }

    private void applyWorkflow(EventReportEntity entity, Optional<WorkflowDetail> workflow) {
        if (workflow.isEmpty()) {
            entity.setWorkflowId(null);
            entity.setWorkflowStatus(null);
            entity.setLastWorkflowActionAt(null);
            return;
        }

        WorkflowDetail detail = workflow.get();
        entity.setWorkflowId(detail.workflowId());
        entity.setWorkflowStatus(detail.status());
        entity.setSubmissionCount(detail.submissionCount());
        entity.setLastWorkflowActionAt(detail.lastActionAt());
    }

    private EventReportView toView(EventReportEntity entity) {
        return new EventReportView(
            entity.getEventId(),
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
            entity.getWorkflowId(),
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