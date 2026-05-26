# Step 10 Summary

## What Was Implemented
- Added the audit schema with a dedicated `audit.audit_record` table and indexes for aggregate, actor, action, and occurred-at filters.
- Implemented the audit module domain model, persistence entity, repository, and query service.
- Subscribed the audit module to internal event and workflow domain events for event creation, update, submission, attachment registration, review start, send-back, approval, and rejection.
- Persisted aggregate metadata, actor snapshots, correlation id, serialized payload, and timestamps for each audit record.
- Exposed `GET /api/v1/audit` with filters for aggregate type, aggregate id, actor user id, source module, action type, and time window.
- Added integration coverage for audit ingestion from event, workflow, and attachment flows, plus authorization checks for audit access.

## Main Decisions
- Kept audit as its own module with persistence in the `audit` schema and no repository-level coupling to event or workflow tables.
- Used existing in-process domain events from the event and workflow modules as the audit ingestion seam.
- Switched audit listeners to synchronous Spring event listeners so audit writes participate in the same transaction as the originating business action.
- Kept correlation id optional and sourced from MDC when present, without introducing a dedicated request correlation filter yet.
- Restricted audit query access to `ADMIN` and `AUDITOR` roles through method security.
- Used a single filtered query endpoint instead of several narrow audit lookup endpoints.

## Main Files Created or Changed
- apps/backend/src/main/resources/db/migration/V050__audit_create_records.sql
- apps/backend/src/main/java/com/dataflare/audit/domain/AuditSourceModule.java
- apps/backend/src/main/java/com/dataflare/audit/domain/AuditAggregateType.java
- apps/backend/src/main/java/com/dataflare/audit/domain/AuditActionType.java
- apps/backend/src/main/java/com/dataflare/audit/application/AuditQueryValidationException.java
- apps/backend/src/main/java/com/dataflare/audit/application/AuditRecordView.java
- apps/backend/src/main/java/com/dataflare/audit/application/AuditRecordService.java
- apps/backend/src/main/java/com/dataflare/audit/application/AuditEventListener.java
- apps/backend/src/main/java/com/dataflare/audit/infrastructure/AuditRecordEntity.java
- apps/backend/src/main/java/com/dataflare/audit/infrastructure/AuditRecordRepository.java
- apps/backend/src/main/java/com/dataflare/audit/api/AuditController.java
- apps/backend/src/main/java/com/dataflare/audit/api/AuditRecordResponse.java
- apps/backend/src/main/java/com/dataflare/platform/error/GlobalExceptionHandler.java
- apps/backend/src/test/java/com/dataflare/audit/api/AuditIntegrationTest.java
- IMPLEMENTATION_PLAN.md

## Main Classes, Functions, Endpoints, or Components
- `AuditRecordService`
- `AuditEventListener`
- `AuditRecordRepository`
- `AuditController`
- `GET /api/v1/audit`
- `AuditIntegrationTest`

## Verification
- `./mvnw -Dtest=AuditIntegrationTest test`
- `./mvnw test`
- Backend diagnostics in the edited files reported no compile or analysis errors after the final changes.

## Notes for the Next Step
- Step 11 can project audit-relevant lifecycle information without touching event or workflow write models directly.
- The audit API currently returns Spring Data `Page` JSON as-is; if the frontend needs a stable page envelope later, Step 17 or Step 13 should standardize pageable serialization.
- Correlation ids are persisted when present in MDC, so Step 13 can add request correlation generation without changing the Step 10 storage model.
