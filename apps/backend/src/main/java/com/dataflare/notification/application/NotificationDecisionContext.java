package com.dataflare.notification.application;

import com.dataflare.workflow.domain.WorkflowStatus;

public record NotificationDecisionContext(
    WorkflowStatus workflowStatus,
    String actorDisplayName,
    String actorEmail,
    String justification
) {
}