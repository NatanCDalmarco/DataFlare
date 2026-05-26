# Step 09 Summary

## What Was Implemented
- Added the workflow schema with one workflow instance per submitted event and immutable decision history records.
- Implemented workflow APIs for status lookup, review start, send-back, approve, and reject actions.
- Enforced role-aware transition rules in both the API layer and the workflow application service.
- Added an event-to-workflow submission seam so workflow state is synchronized immediately when an event is submitted or resubmitted.
- Extended event status handling so sent-back events can be edited, receive new evidence, and be resubmitted without bypassing workflow rules.
- Added integration coverage for approval flow, send-back correction flow, attachment upload after send-back, and invalid role or state transitions.

## Main Decisions
- Kept workflow persistence in the `workflow` schema and kept event persistence in the `event` schema; cross-module collaboration happens only through application-layer facades.
- Used one workflow instance per event with append-only decision history instead of recreating workflow rows on every resubmission.
- Allowed `SUPERVISOR` and `MANAGER` to start review, limited `SUPERVISOR` to send-back, and limited `MANAGER` to approve or reject.
- Treated `SENT_BACK` as the only non-draft editable post-submission state so operators can correct the event and upload more evidence before resubmitting.
- Synchronized workflow submission inside the event submit transaction so `/api/v1/workflows/{eventId}` is immediately consistent after submission.
- Implemented the effective lifecycle as `DRAFT -> SUBMITTED -> UNDER_REVIEW -> APPROVED | REJECTED | SENT_BACK -> SUBMITTED`.

## Main Files Created or Changed
- apps/backend/src/main/resources/db/migration/V040__workflow_create_tables.sql
- apps/backend/src/main/java/com/dataflare/workflow/domain/WorkflowStatus.java
- apps/backend/src/main/java/com/dataflare/workflow/domain/WorkflowActionType.java
- apps/backend/src/main/java/com/dataflare/workflow/domain/WorkflowReviewStarted.java
- apps/backend/src/main/java/com/dataflare/workflow/domain/WorkflowSentBack.java
- apps/backend/src/main/java/com/dataflare/workflow/domain/WorkflowApproved.java
- apps/backend/src/main/java/com/dataflare/workflow/domain/WorkflowRejected.java
- apps/backend/src/main/java/com/dataflare/workflow/application/WorkflowActionCommand.java
- apps/backend/src/main/java/com/dataflare/workflow/application/WorkflowDecisionDetail.java
- apps/backend/src/main/java/com/dataflare/workflow/application/WorkflowDetail.java
- apps/backend/src/main/java/com/dataflare/workflow/application/WorkflowService.java
- apps/backend/src/main/java/com/dataflare/workflow/application/WorkflowSubmissionFacade.java
- apps/backend/src/main/java/com/dataflare/workflow/application/WorkflowNotFoundException.java
- apps/backend/src/main/java/com/dataflare/workflow/application/WorkflowStateConflictException.java
- apps/backend/src/main/java/com/dataflare/workflow/application/WorkflowAuthorizationException.java
- apps/backend/src/main/java/com/dataflare/workflow/application/WorkflowValidationException.java
- apps/backend/src/main/java/com/dataflare/workflow/infrastructure/WorkflowInstanceEntity.java
- apps/backend/src/main/java/com/dataflare/workflow/infrastructure/WorkflowDecisionEntity.java
- apps/backend/src/main/java/com/dataflare/workflow/infrastructure/WorkflowInstanceRepository.java
- apps/backend/src/main/java/com/dataflare/workflow/infrastructure/WorkflowDecisionRepository.java
- apps/backend/src/main/java/com/dataflare/workflow/api/WorkflowActionRequest.java
- apps/backend/src/main/java/com/dataflare/workflow/api/WorkflowDecisionResponse.java
- apps/backend/src/main/java/com/dataflare/workflow/api/WorkflowResponse.java
- apps/backend/src/main/java/com/dataflare/workflow/api/WorkflowController.java
- apps/backend/src/main/java/com/dataflare/event/application/EventWorkflowFacade.java
- apps/backend/src/main/java/com/dataflare/event/application/FlaringEventService.java
- apps/backend/src/main/java/com/dataflare/event/application/EventAttachmentService.java
- apps/backend/src/main/java/com/dataflare/event/domain/EventStatus.java
- apps/backend/src/main/java/com/dataflare/platform/error/GlobalExceptionHandler.java
- apps/backend/src/test/java/com/dataflare/workflow/api/WorkflowIntegrationTest.java
- IMPLEMENTATION_PLAN.md

## Main Classes, Functions, Endpoints, or Components
- `WorkflowService`
- `WorkflowSubmissionFacade`
- `EventWorkflowFacade`
- `WorkflowController`
- `POST /api/v1/workflows/{eventId}/review`
- `POST /api/v1/workflows/{eventId}/send-back`
- `POST /api/v1/workflows/{eventId}/approve`
- `POST /api/v1/workflows/{eventId}/reject`
- `GET /api/v1/workflows/{eventId}`
- `WorkflowIntegrationTest`

## Notes for the Next Step
- Step 10 can consume workflow domain events and decision history directly without querying event tables.
- Workflow decision history already stores actor snapshots and justification text, which gives the audit module a stable ingestion source.
- The reporting and notification steps can react to `WorkflowReviewStarted`, `WorkflowSentBack`, `WorkflowApproved`, and `WorkflowRejected` without changing the Step 09 API contract.