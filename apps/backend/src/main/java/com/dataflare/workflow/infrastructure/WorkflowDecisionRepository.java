package com.dataflare.workflow.infrastructure;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkflowDecisionRepository extends JpaRepository<WorkflowDecisionEntity, UUID> {

    List<WorkflowDecisionEntity> findAllByWorkflowInstanceIdOrderByCreatedAtAsc(UUID workflowInstanceId);
}