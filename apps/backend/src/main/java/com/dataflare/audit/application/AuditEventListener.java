package com.dataflare.audit.application;

import com.dataflare.audit.domain.AuditActionType;
import com.dataflare.audit.domain.AuditAggregateType;
import com.dataflare.audit.domain.AuditSourceModule;
import com.dataflare.event.domain.AttachmentRegistered;
import com.dataflare.event.domain.EventCreated;
import com.dataflare.event.domain.EventSubmitted;
import com.dataflare.event.domain.EventUpdated;
import com.dataflare.workflow.domain.WorkflowApproved;
import com.dataflare.workflow.domain.WorkflowRejected;
import com.dataflare.workflow.domain.WorkflowReviewStarted;
import com.dataflare.workflow.domain.WorkflowSentBack;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.context.event.EventListener;

@Component
public class AuditEventListener {

    private final AuditRecordService auditRecordService;

    public AuditEventListener(AuditRecordService auditRecordService) {
        this.auditRecordService = auditRecordService;
    }

    @EventListener
    public void onEventCreated(EventCreated event) {
        auditRecordService.record(
            AuditSourceModule.EVENT,
            AuditActionType.EVENT_CREATED,
            AuditAggregateType.EVENT,
            event.eventId(),
            event.actorUserId(),
            event.occurredOn(),
            Map.of("eventId", event.eventId())
        );
    }

    @EventListener
    public void onEventUpdated(EventUpdated event) {
        auditRecordService.record(
            AuditSourceModule.EVENT,
            AuditActionType.EVENT_UPDATED,
            AuditAggregateType.EVENT,
            event.eventId(),
            event.actorUserId(),
            event.occurredOn(),
            Map.of("eventId", event.eventId())
        );
    }

    @EventListener
    public void onEventSubmitted(EventSubmitted event) {
        auditRecordService.record(
            AuditSourceModule.EVENT,
            AuditActionType.EVENT_SUBMITTED,
            AuditAggregateType.EVENT,
            event.eventId(),
            event.actorUserId(),
            event.occurredOn(),
            Map.of("eventId", event.eventId())
        );
    }

    @EventListener
    public void onAttachmentRegistered(AttachmentRegistered event) {
        auditRecordService.record(
            AuditSourceModule.EVENT,
            AuditActionType.ATTACHMENT_REGISTERED,
            AuditAggregateType.ATTACHMENT,
            event.attachmentId(),
            event.actorUserId(),
            event.occurredOn(),
            Map.of(
                "eventId", event.eventId(),
                "attachmentId", event.attachmentId()
            )
        );
    }

    @EventListener
    public void onWorkflowReviewStarted(WorkflowReviewStarted event) {
        auditRecordService.record(
            AuditSourceModule.WORKFLOW,
            AuditActionType.WORKFLOW_REVIEW_STARTED,
            AuditAggregateType.WORKFLOW,
            event.workflowId(),
            event.actorUserId(),
            event.occurredOn(),
            Map.of(
                "workflowId", event.workflowId(),
                "eventId", event.eventId()
            )
        );
    }

    @EventListener
    public void onWorkflowSentBack(WorkflowSentBack event) {
        auditRecordService.record(
            AuditSourceModule.WORKFLOW,
            AuditActionType.WORKFLOW_SENT_BACK,
            AuditAggregateType.WORKFLOW,
            event.workflowId(),
            event.actorUserId(),
            event.occurredOn(),
            Map.of(
                "workflowId", event.workflowId(),
                "eventId", event.eventId()
            )
        );
    }

    @EventListener
    public void onWorkflowApproved(WorkflowApproved event) {
        auditRecordService.record(
            AuditSourceModule.WORKFLOW,
            AuditActionType.WORKFLOW_APPROVED,
            AuditAggregateType.WORKFLOW,
            event.workflowId(),
            event.actorUserId(),
            event.occurredOn(),
            Map.of(
                "workflowId", event.workflowId(),
                "eventId", event.eventId()
            )
        );
    }

    @EventListener
    public void onWorkflowRejected(WorkflowRejected event) {
        auditRecordService.record(
            AuditSourceModule.WORKFLOW,
            AuditActionType.WORKFLOW_REJECTED,
            AuditAggregateType.WORKFLOW,
            event.workflowId(),
            event.actorUserId(),
            event.occurredOn(),
            Map.of(
                "workflowId", event.workflowId(),
                "eventId", event.eventId()
            )
        );
    }
}
