# Step 08 Summary

## What Was Implemented
- Added attachment metadata persistence in the `event` schema with version history and non-overwrite object tracking.
- Implemented a storage port for event attachments and a local MinIO-backed adapter for runtime use.
- Added attachment upload behavior under the existing event API using multipart form data.
- Added attachment metadata retrieval endpoints for per-event listing and detail lookup.
- Enforced allowed extensions, empty-file rejection, the 20 MB limit, and draft-only upload rules.
- Added test-profile storage support and integration coverage for successful uploads, version increments, validation failures, missing ids, and invalid event state transitions.

## Main Decisions
- Kept Step 08 inside the existing `event` module and did not change Step 07 event payloads or ownership boundaries.
- Stored cross-cutting attachment references only by `eventId`, preserving the one-module ownership rule.
- Versioned attachments by event plus normalized filename so re-uploading the same filename creates a new metadata row and a new object key instead of mutating an existing record.
- Exposed metadata-only retrieval endpoints in Step 08 and left binary download behavior for a later step if needed.
- Used a MinIO adapter outside the test profile and a test-scoped in-memory storage implementation so the backend suite stays deterministic while the runtime path still targets MinIO.

## Main Files Created or Changed
- apps/backend/src/main/resources/db/migration/V031__event_create_attachment_tables.sql
- apps/backend/src/main/java/com/dataflare/event/domain/AttachmentObjectStorage.java
- apps/backend/src/main/java/com/dataflare/event/domain/StoreAttachmentRequest.java
- apps/backend/src/main/java/com/dataflare/event/domain/StoredAttachmentObject.java
- apps/backend/src/main/java/com/dataflare/event/domain/AttachmentRegistered.java
- apps/backend/src/main/java/com/dataflare/event/application/EventAttachmentProperties.java
- apps/backend/src/main/java/com/dataflare/event/application/AttachmentUploadCommand.java
- apps/backend/src/main/java/com/dataflare/event/application/EventAttachmentDetail.java
- apps/backend/src/main/java/com/dataflare/event/application/EventAttachmentService.java
- apps/backend/src/main/java/com/dataflare/event/application/AttachmentNotFoundException.java
- apps/backend/src/main/java/com/dataflare/event/application/AttachmentValidationException.java
- apps/backend/src/main/java/com/dataflare/event/application/AttachmentStorageException.java
- apps/backend/src/main/java/com/dataflare/event/infrastructure/EventAttachmentEntity.java
- apps/backend/src/main/java/com/dataflare/event/infrastructure/EventAttachmentRepository.java
- apps/backend/src/main/java/com/dataflare/event/infrastructure/MinioAttachmentObjectStorage.java
- apps/backend/src/main/java/com/dataflare/event/api/AttachmentUploadRequest.java
- apps/backend/src/main/java/com/dataflare/event/api/EventAttachmentResponse.java
- apps/backend/src/main/java/com/dataflare/event/api/FlaringEventController.java
- apps/backend/src/main/java/com/dataflare/platform/error/GlobalExceptionHandler.java
- apps/backend/src/main/resources/application.properties
- apps/backend/pom.xml
- apps/backend/src/test/java/com/dataflare/event/infrastructure/InMemoryAttachmentObjectStorage.java
- apps/backend/src/test/java/com/dataflare/event/api/EventAttachmentIntegrationTest.java
- IMPLEMENTATION_PLAN.md

## Main Classes, Functions, Endpoints, or Components
- `EventAttachmentService`
- `MinioAttachmentObjectStorage`
- `EventAttachmentEntity`
- `AttachmentObjectStorage`
- `POST /api/v1/events/{eventId}/attachments`
- `GET /api/v1/events/{eventId}/attachments`
- `GET /api/v1/events/{eventId}/attachments/{attachmentId}`
- `EventAttachmentIntegrationTest`

## Notes for the Next Step
- Step 09 can treat submitted events plus immutable attachment metadata as the workflow handoff point without changing the Step 08 upload contract.
- The attachment metadata model already preserves version history, so later review and audit work can reference evidence records without mutating prior evidence.
- If a later step needs binary download or signed access, it can build on the stored `objectKey` without changing the public metadata contract introduced here.