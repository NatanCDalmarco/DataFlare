package com.dataflare.workflow.application;

import com.dataflare.event.application.EventWorkflowFacade;
import com.dataflare.event.domain.EventSubmitted;
import com.dataflare.identity.application.IdentityUserFacade;
import com.dataflare.identity.application.UserAccountSummary;
import com.dataflare.identity.domain.AuthenticatedUser;
import com.dataflare.identity.domain.RoleName;
import com.dataflare.reporting.application.WorkflowInboxFilter;
import com.dataflare.reporting.application.WorkflowInboxReportingFacade;
import com.dataflare.workflow.domain.WorkflowActionType;
import com.dataflare.workflow.domain.WorkflowApproved;
import com.dataflare.workflow.domain.WorkflowRejected;
import com.dataflare.workflow.domain.WorkflowReviewStarted;
import com.dataflare.workflow.domain.WorkflowSentBack;
import com.dataflare.workflow.domain.WorkflowStatus;
import com.dataflare.workflow.infrastructure.WorkflowDecisionEntity;
import com.dataflare.workflow.infrastructure.WorkflowDecisionRepository;
import com.dataflare.workflow.infrastructure.WorkflowInstanceEntity;
import com.dataflare.workflow.infrastructure.WorkflowInstanceRepository;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkflowService {

    private final WorkflowInstanceRepository workflowInstanceRepository;
    private final WorkflowDecisionRepository workflowDecisionRepository;
    private final IdentityUserFacade identityUserFacade;
    private final EventWorkflowFacade eventWorkflowFacade;
    private final WorkflowInboxReportingFacade workflowInboxReportingFacade;
    private final ApplicationEventPublisher applicationEventPublisher;

    public WorkflowService(
        WorkflowInstanceRepository workflowInstanceRepository,
        WorkflowDecisionRepository workflowDecisionRepository,
        IdentityUserFacade identityUserFacade,
        EventWorkflowFacade eventWorkflowFacade,
        WorkflowInboxReportingFacade workflowInboxReportingFacade,
        ApplicationEventPublisher applicationEventPublisher
    ) {
        this.workflowInstanceRepository = workflowInstanceRepository;
        this.workflowDecisionRepository = workflowDecisionRepository;
        this.identityUserFacade = identityUserFacade;
        this.eventWorkflowFacade = eventWorkflowFacade;
        this.workflowInboxReportingFacade = workflowInboxReportingFacade;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional(readOnly = true)
    public WorkflowDetail getWorkflow(UUID eventId) {
        WorkflowInstanceEntity workflow = findWorkflow(eventId);
        return toDetail(workflow);
    }

    @Transactional(readOnly = true)
    public Page<WorkflowInboxItem> listInbox(List<WorkflowStatus> statuses, UUID unitId, String search, Pageable pageable) {
        return workflowInboxReportingFacade
            .listInbox(new WorkflowInboxFilter(statuses, unitId, search), pageable)
            .map(item -> new WorkflowInboxItem(
                item.eventId(),
                item.workflowId(),
                item.unitId(),
                item.unitCode(),
                item.unitName(),
                item.equipmentId(),
                item.equipmentCode(),
                item.equipmentName(),
                item.reasonId(),
                item.reasonCode(),
                item.reasonName(),
                item.occurredAt(),
                item.burnedVolume(),
                item.description(),
                item.eventStatus(),
                item.workflowStatus(),
                item.submissionCount(),
                item.attachmentCount(),
                item.submittedAt(),
                item.lastWorkflowActionAt(),
                item.createdAt(),
                item.updatedAt()
            ));
    }

    @Transactional(readOnly = true)
    public java.util.Optional<WorkflowDetail> findWorkflowDetail(UUID eventId) {
        return workflowInstanceRepository.findByEventId(eventId).map(this::toDetail);
    }

    @Transactional
    public WorkflowDetail startReview(UUID eventId, WorkflowActionCommand command, AuthenticatedUser authenticatedUser) {
        requireRole(authenticatedUser, RoleName.SUPERVISOR, RoleName.MANAGER);
        WorkflowInstanceEntity workflow = findWorkflow(eventId);
        assertStatus(workflow, WorkflowStatus.SUBMITTED, "start review");

        Instant occurredOn = Instant.now();
        eventWorkflowFacade.markUnderReview(eventId, authenticatedUser);
        workflow.setStatus(WorkflowStatus.UNDER_REVIEW);
        workflow.setLastActionAt(occurredOn);
        workflowInstanceRepository.save(workflow);

        saveDecision(
            workflow,
            WorkflowActionType.REVIEW_STARTED,
            WorkflowStatus.SUBMITTED,
            WorkflowStatus.UNDER_REVIEW,
            authenticatedUser.userId(),
            normalizeJustification(command.justification()),
            occurredOn
        );

        applicationEventPublisher.publishEvent(new WorkflowReviewStarted(
            workflow.getId(), workflow.getEventId(), authenticatedUser.userId(), occurredOn
        ));

        return toDetail(workflow);
    }

    @Transactional
    public WorkflowDetail sendBack(UUID eventId, WorkflowActionCommand command, AuthenticatedUser authenticatedUser) {
        requireRole(authenticatedUser, RoleName.SUPERVISOR);
        WorkflowInstanceEntity workflow = findWorkflow(eventId);
        assertStatus(workflow, WorkflowStatus.UNDER_REVIEW, "send back");

        Instant occurredOn = Instant.now();
        eventWorkflowFacade.markSentBack(eventId, authenticatedUser);
        workflow.setStatus(WorkflowStatus.SENT_BACK);
        workflow.setLastActionAt(occurredOn);
        workflowInstanceRepository.save(workflow);

        saveDecision(
            workflow,
            WorkflowActionType.SENT_BACK,
            WorkflowStatus.UNDER_REVIEW,
            WorkflowStatus.SENT_BACK,
            authenticatedUser.userId(),
            normalizeJustification(command.justification()),
            occurredOn
        );

        applicationEventPublisher.publishEvent(new WorkflowSentBack(
            workflow.getId(), workflow.getEventId(), authenticatedUser.userId(), occurredOn
        ));

        return toDetail(workflow);
    }

    @Transactional
    public WorkflowDetail approve(UUID eventId, WorkflowActionCommand command, AuthenticatedUser authenticatedUser) {
        requireRole(authenticatedUser, RoleName.MANAGER);
        WorkflowInstanceEntity workflow = findWorkflow(eventId);
        assertStatus(workflow, WorkflowStatus.UNDER_REVIEW, "approve");

        Instant occurredOn = Instant.now();
        eventWorkflowFacade.markApproved(eventId, authenticatedUser);
        workflow.setStatus(WorkflowStatus.APPROVED);
        workflow.setLastActionAt(occurredOn);
        workflowInstanceRepository.save(workflow);

        saveDecision(
            workflow,
            WorkflowActionType.APPROVED,
            WorkflowStatus.UNDER_REVIEW,
            WorkflowStatus.APPROVED,
            authenticatedUser.userId(),
            normalizeJustification(command.justification()),
            occurredOn
        );

        applicationEventPublisher.publishEvent(new WorkflowApproved(
            workflow.getId(), workflow.getEventId(), authenticatedUser.userId(), occurredOn
        ));

        return toDetail(workflow);
    }

    @Transactional
    public WorkflowDetail reject(UUID eventId, WorkflowActionCommand command, AuthenticatedUser authenticatedUser) {
        requireRole(authenticatedUser, RoleName.MANAGER);
        WorkflowInstanceEntity workflow = findWorkflow(eventId);
        assertStatus(workflow, WorkflowStatus.UNDER_REVIEW, "reject");

        Instant occurredOn = Instant.now();
        eventWorkflowFacade.markRejected(eventId, authenticatedUser);
        workflow.setStatus(WorkflowStatus.REJECTED);
        workflow.setLastActionAt(occurredOn);
        workflowInstanceRepository.save(workflow);

        saveDecision(
            workflow,
            WorkflowActionType.REJECTED,
            WorkflowStatus.UNDER_REVIEW,
            WorkflowStatus.REJECTED,
            authenticatedUser.userId(),
            normalizeJustification(command.justification()),
            occurredOn
        );

        applicationEventPublisher.publishEvent(new WorkflowRejected(
            workflow.getId(), workflow.getEventId(), authenticatedUser.userId(), occurredOn
        ));

        return toDetail(workflow);
    }

    @Transactional
    public void synchronizeSubmission(EventSubmitted eventSubmitted) {
        WorkflowInstanceEntity workflow = workflowInstanceRepository.findByEventId(eventSubmitted.eventId()).orElse(null);
        Instant occurredOn = eventSubmitted.occurredOn();
        WorkflowStatus previousStatus = null;

        if (workflow == null) {
            workflow = new WorkflowInstanceEntity();
            workflow.setEventId(eventSubmitted.eventId());
            workflow.setStatus(WorkflowStatus.SUBMITTED);
            workflow.setSubmissionCount(1);
            workflow.setLastActionAt(occurredOn);
        } else {
            previousStatus = workflow.getStatus();
            if (previousStatus != WorkflowStatus.SENT_BACK) {
                throw new WorkflowStateConflictException(eventSubmitted.eventId(), previousStatus, "resubmit");
            }
            workflow.setStatus(WorkflowStatus.SUBMITTED);
            workflow.setSubmissionCount(workflow.getSubmissionCount() + 1);
            workflow.setLastActionAt(occurredOn);
        }

        WorkflowInstanceEntity saved = workflowInstanceRepository.save(workflow);
        String justification = previousStatus == null
            ? "Workflow synchronized after event submission."
            : "Workflow synchronized after event resubmission.";

        saveDecision(
            saved,
            WorkflowActionType.SUBMITTED,
            previousStatus,
            WorkflowStatus.SUBMITTED,
            eventSubmitted.actorUserId(),
            justification,
            occurredOn
        );
    }

    private WorkflowInstanceEntity findWorkflow(UUID eventId) {
        return workflowInstanceRepository.findByEventId(eventId)
            .orElseThrow(() -> new WorkflowNotFoundException(eventId));
    }

    private void assertStatus(WorkflowInstanceEntity workflow, WorkflowStatus expectedStatus, String action) {
        if (workflow.getStatus() != expectedStatus) {
            throw new WorkflowStateConflictException(workflow.getEventId(), workflow.getStatus(), action);
        }
    }

    private void requireRole(AuthenticatedUser authenticatedUser, RoleName... allowedRoles) {
        Set<RoleName> allowed = Set.copyOf(Arrays.asList(allowedRoles));
        boolean authorized = authenticatedUser.roles().stream().anyMatch(allowed::contains);
        if (!authorized) {
            throw new WorkflowAuthorizationException("The authenticated user is not allowed to perform this workflow action.");
        }
    }

    private String normalizeJustification(String justification) {
        String normalized = justification == null ? "" : justification.trim();
        if (normalized.isBlank()) {
            throw new WorkflowValidationException("Workflow justification must not be blank.");
        }
        return normalized;
    }

    private void saveDecision(
        WorkflowInstanceEntity workflow,
        WorkflowActionType actionType,
        WorkflowStatus fromStatus,
        WorkflowStatus toStatus,
        UUID actorUserId,
        String justification,
        Instant occurredOn
    ) {
        UserAccountSummary actor = identityUserFacade.getUserSummary(actorUserId);

        WorkflowDecisionEntity decision = new WorkflowDecisionEntity();
        decision.setWorkflowInstance(workflow);
        decision.setEventId(workflow.getEventId());
        decision.setActionType(actionType);
        decision.setFromStatus(fromStatus);
        decision.setToStatus(toStatus);
        decision.setActorUserId(actorUserId);
        decision.setActorDisplayName(actor.displayName());
        decision.setActorEmail(actor.email());
        decision.setJustification(justification);
        decision.setCreatedAt(occurredOn);
        workflowDecisionRepository.save(decision);
    }

    private WorkflowDetail toDetail(WorkflowInstanceEntity workflow) {
        List<WorkflowDecisionDetail> decisions = workflowDecisionRepository
            .findAllByWorkflowInstanceIdOrderByCreatedAtAsc(workflow.getId())
            .stream()
            .map(this::toDecisionDetail)
            .toList();

        return new WorkflowDetail(
            workflow.getId(),
            workflow.getEventId(),
            workflow.getStatus(),
            workflow.getSubmissionCount(),
            workflow.getLastActionAt(),
            workflow.getCreatedAt(),
            workflow.getUpdatedAt(),
            decisions
        );
    }

    private WorkflowDecisionDetail toDecisionDetail(WorkflowDecisionEntity decision) {
        return new WorkflowDecisionDetail(
            decision.getId(),
            decision.getActionType(),
            decision.getFromStatus(),
            decision.getToStatus(),
            decision.getActorUserId(),
            decision.getActorDisplayName(),
            decision.getActorEmail(),
            decision.getJustification(),
            decision.getCreatedAt()
        );
    }
}