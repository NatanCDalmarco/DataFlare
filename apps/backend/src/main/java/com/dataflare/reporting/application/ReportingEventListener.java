package com.dataflare.reporting.application;

import com.dataflare.event.domain.AttachmentRegistered;
import com.dataflare.event.domain.EventCreated;
import com.dataflare.event.domain.EventSubmitted;
import com.dataflare.event.domain.EventUpdated;
import com.dataflare.workflow.domain.WorkflowApproved;
import com.dataflare.workflow.domain.WorkflowRejected;
import com.dataflare.workflow.domain.WorkflowReviewStarted;
import com.dataflare.workflow.domain.WorkflowSentBack;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ReportingEventListener {

    private final EventReportService eventReportService;

    public ReportingEventListener(EventReportService eventReportService) {
        this.eventReportService = eventReportService;
    }

    @EventListener
    public void onEventCreated(EventCreated event) {
        eventReportService.synchronizeEvent(event.eventId());
    }

    @EventListener
    public void onEventUpdated(EventUpdated event) {
        eventReportService.synchronizeEvent(event.eventId());
    }

    @EventListener
    public void onEventSubmitted(EventSubmitted event) {
        eventReportService.synchronizeEvent(event.eventId());
    }

    @EventListener
    public void onAttachmentRegistered(AttachmentRegistered event) {
        eventReportService.synchronizeAttachment(event.eventId());
    }

    @EventListener
    public void onWorkflowReviewStarted(WorkflowReviewStarted event) {
        eventReportService.synchronizeWorkflow(event.eventId());
    }

    @EventListener
    public void onWorkflowSentBack(WorkflowSentBack event) {
        eventReportService.synchronizeWorkflow(event.eventId());
    }

    @EventListener
    public void onWorkflowApproved(WorkflowApproved event) {
        eventReportService.synchronizeWorkflow(event.eventId());
    }

    @EventListener
    public void onWorkflowRejected(WorkflowRejected event) {
        eventReportService.synchronizeWorkflow(event.eventId());
    }
}