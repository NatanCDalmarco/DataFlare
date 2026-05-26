package com.dataflare.reporting.application;

import com.dataflare.workflow.domain.WorkflowStatus;
import java.util.List;
import java.util.UUID;

public record WorkflowInboxFilter(List<WorkflowStatus> statuses, UUID unitId, String search) {
}