package com.dataflare.notification.application;

import com.dataflare.event.domain.EventSubmitted;
import com.dataflare.workflow.domain.WorkflowApproved;
import com.dataflare.workflow.domain.WorkflowRejected;
import com.dataflare.workflow.domain.WorkflowSentBack;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationEventListener {

    private final NotificationService notificationService;

    public NotificationEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEventSubmitted(EventSubmitted event) {
        notificationService.notifyEventSubmitted(event.eventId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onWorkflowSentBack(WorkflowSentBack event) {
        notificationService.notifyWorkflowSentBack(event.eventId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onWorkflowApproved(WorkflowApproved event) {
        notificationService.notifyWorkflowApproved(event.eventId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onWorkflowRejected(WorkflowRejected event) {
        notificationService.notifyWorkflowRejected(event.eventId());
    }
}