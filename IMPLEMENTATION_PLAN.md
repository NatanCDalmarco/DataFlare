# IMPLEMENTATION_PLAN.md

## Purpose

This document is the execution plan for building DataFlare as a modular monolith.

It is written so a coding AI can receive a short prompt such as:

- read the project files and implement step 1
- read the project files and implement step 7
- read the project files and implement step 14

and still execute the correct scope with minimal ambiguity.

This plan replaces the earlier microservices-oriented plan.

---

## Mandatory Reading Order Before Any Step

Before implementing any step, the coding AI must read:

1. README.md
2. ARQUITETURA.md
3. AI_REAMDME.md
4. docs/MODULE_BOUNDARIES.md
5. IMPLEMENTATION_PLAN.md

---

## Global Execution Rules

1. The locked architecture is a modular monolith.
2. The backend lives only in `apps/backend`.
3. The frontend lives only in `apps/web`.
4. All external APIs must live under `/api/v1`.
5. The backend uses one PostgreSQL database named `dataflare`.
6. Each backend module owns its schema and must not read another module's tables through repositories.
7. Reporting must use its own projection tables in the `reporting` schema.
8. Phase 1 internal integration is in-process only. Do not introduce RabbitMQ.
9. Attachments use MinIO locally and must follow the allowed formats and 20 MB size limit.
10. Authentication in phase 1 is internal JWT + refresh token.
11. Email is the only notification channel in phase 1.
12. Do not physically delete event history or attachment objects in phase 1.
13. Every meaningful behavior step must add or update tests.
14. Each completed step must update the status table and its summary file.

---

## Step Status Table

| Step | Title | Status |
|---|---|---|
| 01 | Repository Foundation and Local Runtime Scaffold | Completed |
| 02 | Backend Bootstrap and Platform Skeleton | Completed |
| 03 | Frontend Bootstrap and Design Foundation | Completed |
| 04 | Identity Authentication Core | Completed |
| 05 | User Administration and Authorization | Completed |
| 06 | Catalog Module | Completed |
| 07 | Event Module Core | Completed |
| 08 | Attachment and Evidence Handling | Completed |
| 09 | Workflow Module | Completed |
| 10 | Audit Trail Module | Completed |
| 11 | Reporting Read Model and Export | Completed |
| 12 | Notification Module | Completed |
| 13 | API Hardening and Observability Baseline | Completed |
| 14 | Frontend Authenticated Shell | Completed |
| 15 | Frontend Administration and Catalog Flows | Completed |
| 16 | Frontend Event Registration and Evidence Flows | Completed |
| 17 | Frontend Workflow, Reporting, and Audit Flows | Completed |
| 18 | End-to-End Quality Hardening and MVP Validation | Completed |

---

## Step Dependencies Overview

- Step 01 is the root prerequisite for all other steps.
- Steps 02 and 03 depend on Step 01.
- Step 04 depends on Steps 01 and 02.
- Step 05 depends on Step 04.
- Step 06 depends on Step 02 and should be implemented after Step 05 for a cleaner learning order.
- Step 07 depends on Step 06.
- Step 08 depends on Step 07.
- Step 09 depends on Steps 05, 06, and 07.
- Step 10 depends on Steps 07 and 09.
- Step 11 depends on Steps 07, 08, and 09.
- Step 12 depends on Steps 04, 07, and 09.
- Step 13 depends on Steps 04 through 12.
- Step 14 depends on Steps 03 and 04.
- Step 15 depends on Steps 05, 06, and 14.
- Step 16 depends on Steps 07, 08, and 14.
- Step 17 depends on Steps 09, 10, 11, 12, and 14.
- Step 18 depends on all prior steps.

---

## Step 01 - Repository Foundation and Local Runtime Scaffold

### Objective
Create the implementation baseline for the modular monolith repository and local runtime.

### Scope
Repository structure and local infrastructure only. No business logic.

### Tasks
1. Ensure the repository structure matches the locked modular monolith layout.
2. Keep only `apps/backend` and `apps/web` as product application folders.
3. Create local infrastructure under `infra/docker` for PostgreSQL, MinIO, and MailHog.
4. Add a PostgreSQL initialization strategy for creating the `dataflare` database if needed.
5. Create or update `.env.example` with local development variables aligned with the monolith.
6. Add minimal usage notes for local infrastructure if needed.
7. Preserve `docs/step-summaries/` for execution traceability.

### Deliverables
- modular monolith repository scaffold
- Docker Compose file for local runtime
- environment baseline file
- infrastructure helper files if needed

### Non-Goals
- no backend Spring Boot app yet
- no frontend app yet
- no domain code

### Acceptance Criteria
- no microservice folder structure remains in active guidance
- local runtime targets only PostgreSQL, MinIO, and MailHog
- environment variables align with the monolith plan
- the repo is ready for backend and frontend bootstrap

### Testing Expectations
- validate Docker Compose syntax
- verify the compose setup can start the declared services if the environment allows it

### Required Summary File
- `docs/step-summaries/STEP-01-SUMMARY.md`

---

## Step 02 - Backend Bootstrap and Platform Skeleton

### Objective
Create the backend application skeleton with the official modular structure and platform-level foundations.

### Scope
Backend bootstrap only.

### Tasks
1. Create the Spring Boot project in `apps/backend`.
2. Use Java 21 and Maven Wrapper.
3. Add dependencies for Spring Web, Spring Security, Spring Data JPA, Flyway, PostgreSQL, validation, actuator, Lombok, and springdoc-openapi.
4. Create the root package `com.dataflare`.
5. Create the module package structure defined in `docs/MODULE_BOUNDARIES.md`.
6. Add platform-level configuration for health, OpenAPI, basic logging, and application properties separation.
7. Add CORS configuration for local development that allows the frontend origin (for example, `http://localhost:3000`) and document intended local origins.
8. Establish a Flyway migration naming convention so migrations are predictable and module-scoped (suggestion: `V{NNN}__{module}_{description}.sql` or organize under `db/migration/{module}/V{NNN}__{description}.sql`).
9. Configure the single PostgreSQL datasource for the `dataflare` database.
10. Add starter Flyway support.
11. Add starter tests proving the application boots.
12. Add a multi-stage Dockerfile using Eclipse Temurin 21 JRE Alpine.

### Deliverables
- working backend skeleton in `apps/backend`
- Maven Wrapper
- module package scaffolding
- base configuration and Dockerfile
- boot test coverage

### Non-Goals
- no real auth flow yet
- no domain endpoints beyond health or minimal bootstrap endpoint if needed
- no frontend integration yet

### Acceptance Criteria
- backend builds successfully
- bootstraps with the official module structure
- connects to the configured datasource when available
- includes a health endpoint and OpenAPI baseline

### Testing Expectations
- application boot test
- configuration smoke coverage for the active local profile

### Required Summary File
- `docs/step-summaries/STEP-02-SUMMARY.md`

---

## Step 03 - Frontend Bootstrap and Design Foundation

### Objective
Create the frontend application foundation aligned with the approved stack and project structure.

### Scope
Frontend bootstrap only.

### Tasks
1. Create the React 19 + TypeScript + Vite app in `apps/web`.
2. Add Material UI, React Router, TanStack Query, React Hook Form, Zod, and Recharts.
3. Create a domain-oriented folder structure for auth, admin, catalog, events, workflow, reports, audit, and shared UI.
4. Add theme and layout foundations.
5. Add a base HTTP client abstraction for backend communication.
6. Add starter test configuration if practical.
7. Add a Dockerfile only if it materially supports later steps.

### Deliverables
- working frontend bootstrap
- domain-oriented folder structure
- theme and app shell placeholder
- base HTTP client abstraction

### Non-Goals
- no real authentication flow yet
- no business screens beyond placeholders

### Acceptance Criteria
- frontend runs locally
- project structure supports the planned domains cleanly
- UI foundations are ready for authenticated navigation later

### Testing Expectations
- frontend smoke test or starter test harness validation

### Required Summary File
- `docs/step-summaries/STEP-03-SUMMARY.md`

---

## Step 04 - Identity Authentication Core

### Objective
Implement the authentication core for phase 1.

### Scope
Identity authentication only.

### Tasks
1. Model users, roles, and refresh tokens.
2. Create Flyway migrations in the `identity` schema.
3. Implement password hashing.
4. Implement login endpoint.
5. Implement refresh token endpoint.
6. Implement current-user lookup endpoint.
7. Seed at least one local admin user safely.
8. Wire JWT validation into the security layer.
9. Document OpenAPI contracts.

### Deliverables
- working login flow
- JWT and refresh token handling
- seeded local admin strategy
- identity schema migrations
- tests covering the auth flow

### Non-Goals
- no user CRUD beyond what is required for auth core
- no SSO
- no MFA

### Acceptance Criteria
- valid users can log in
- invalid credentials fail predictably
- refresh flow works
- protected endpoints can require JWT authentication

### Testing Expectations
- integration tests for login success and failure
- integration tests for refresh token behavior
- unit or integration coverage for password handling and token validation paths

### Required Summary File
- `docs/step-summaries/STEP-04-SUMMARY.md`

---

## Step 05 - User Administration and Authorization

### Objective
Implement user administration and explicit role-aware authorization behavior.

### Scope
Identity administration and access control rules.

### Tasks
1. Add user management APIs needed for phase 1.
2. Add role assignment and status management behavior.
3. Enforce role-based access rules for admin-only identity management actions.
4. Add any additional identity queries needed by other modules.
5. Document OpenAPI contracts.

### Deliverables
- user administration endpoints
- role assignment behavior
- explicit authorization rules
- tests covering protected identity operations

### Non-Goals
- no self-signup
- no advanced password reset workflow unless explicitly needed as minimal admin support

### Acceptance Criteria
- admins can manage users and roles
- non-admin access is rejected correctly
- identity module is ready to support the rest of the backend

### Testing Expectations
- integration tests for admin-only access
- validation tests for user creation and update rules

### Required Summary File
- `docs/step-summaries/STEP-05-SUMMARY.md`

---

## Step 06 - Catalog Module

### Objective
Implement the operational reference data required by the rest of the product.

### Scope
Catalog domain only.

### Tasks
1. Model units, equipment, and reason catalogs.
2. Create Flyway migrations in the `catalog` schema.
3. Implement CRUD APIs with filters and pagination where appropriate.
4. Enforce uniqueness and active/inactive rules.
5. Provide application-layer query or validation services that other modules can use.
6. Document OpenAPI contracts.

### Deliverables
- catalog schema and persistence
- CRUD APIs for phase 1 reference data
- validation rules
- tests and documentation

### Non-Goals
- no advanced master-data workflow
- no import/export pipeline unless required later by another step

### Acceptance Criteria
- units, equipment, and reasons can be created and queried consistently
- duplicate-sensitive fields are protected
- the module can support event validation later without restructuring

### Testing Expectations
- integration tests for create, update, list, and validation errors
- duplicate-prevention coverage for key unique fields

### Required Summary File
- `docs/step-summaries/STEP-06-SUMMARY.md`

---

## Step 07 - Event Module Core

### Objective
Implement the core flaring event registration behavior without file upload yet.

### Scope
Event registration domain only, excluding binary attachment upload.

### Tasks
1. Model the flaring event aggregate.
2. Create Flyway migrations in the `event` schema.
3. Implement create, update, detail, and submit endpoints.
4. Enforce required-field validation and state rules.
5. Store cross-module references as IDs only.
6. Publish internal domain events from the Event module where they add value for later steps.
7. Document OpenAPI contracts.

### Deliverables
- event aggregate and persistence
- event APIs for create, update, detail, and submit
- domain event hooks for later internal consumers
- tests and documentation

### Non-Goals
- no attachment object upload yet
- no workflow approval actions yet

### Acceptance Criteria
- operators can create and update events in allowed states
- submit behavior exists and enforces state constraints
- the module is ready for attachments and workflow integration

### Testing Expectations
- integration tests for create, update, detail, and submit
- tests for invalid state transitions and missing required fields

### Required Summary File
- `docs/step-summaries/STEP-07-SUMMARY.md`

---

## Step 08 - Attachment and Evidence Handling

### Objective
Implement attachment metadata and file handling for event evidence.

### Scope
Event attachments and storage integration only.

### Tasks
1. Model attachment metadata in the `event` schema.
2. Add storage abstraction for object operations.
3. Implement local MinIO integration.
4. Implement attachment upload behavior for event evidence.
5. Enforce allowed file types and 20 MB maximum size.
6. Prevent overwrite semantics and preserve version history rules.
7. Add attachment retrieval metadata APIs as needed.
8. Document OpenAPI contracts.

### Deliverables
- attachment metadata persistence
- MinIO-backed local storage adapter
- attachment upload behavior
- tests and documentation

### Non-Goals
- no physical deletion flow
- no Azure Blob implementation yet beyond a clean extension point

### Acceptance Criteria
- valid files can be attached to events
- invalid type or oversize files are rejected predictably
- attachment records remain traceable and non-destructive

### Testing Expectations
- integration tests for upload validation rules
- MinIO-backed integration coverage when practical
- tests for attachment metadata persistence

### Required Summary File
- `docs/step-summaries/STEP-08-SUMMARY.md`

---

## Step 09 - Workflow Module

### Objective
Implement review, send-back, approve, and reject behavior.

### Scope
Workflow domain only.

### Tasks
1. Define and document the workflow state machine (suggested baseline: `DRAFT → SUBMITTED → UNDER_REVIEW → APPROVED | REJECTED | SENT_BACK`) including allowed transitions, role constraints, and any edit restrictions; provide a simple state diagram for implementers.
2. Model workflow instance and decision history in the `workflow` schema.
3. Implement APIs for review actions.
4. Enforce role-aware transition rules.
5. Enforce valid workflow transitions only.
6. Persist decision justifications.
7. Integrate with event state progression where required through application-layer collaboration.
8. Publish internal domain events for audit, reporting, and notification steps.
9. Document OpenAPI contracts.

### Deliverables
- workflow persistence and APIs
- transition rules and decision history
- internal domain event publication
- tests and documentation

### Non-Goals
- no BPM engine
- no asynchronous broker integration

### Acceptance Criteria
- supervisors and managers are constrained to the correct actions
- invalid transitions are rejected
- workflow decisions are traceable and ready for downstream internal consumers

### Testing Expectations
- integration tests for all allowed transitions
- negative tests for forbidden roles and invalid states

### Required Summary File
- `docs/step-summaries/STEP-09-SUMMARY.md`

---

## Step 10 - Audit Trail Module

### Objective
Turn audit into a real module backed by internal domain events and query APIs.

### Scope
Audit domain only.

### Tasks
1. Model audit records in the `audit` schema.
2. Consume relevant internal domain events from event and workflow actions.
3. Persist actor, aggregate, action, correlation, and payload details.
4. Implement query APIs by aggregate, actor, and time window.
5. Document OpenAPI contracts.

### Deliverables
- audit persistence
- internal event listeners
- audit query APIs
- tests and documentation

### Non-Goals
- no advanced retention or legal hold features

### Acceptance Criteria
- important actions appear in audit records
- audit information is queryable and useful for compliance review
- audit logic remains decoupled from primary transaction scripts where practical

### Testing Expectations
- integration tests for audit ingestion from internal events
- query API tests for the main filter paths

### Required Summary File
- `docs/step-summaries/STEP-10-SUMMARY.md`

---

## Step 11 - Reporting Read Model and Export

### Objective
Implement projection-based reporting inside the modular monolith.

### Scope
Reporting domain only.

### Tasks
1. Model reporting projection tables in the `reporting` schema.
2. Consume internal domain events from event and workflow modules.
3. Build projection updaters for lifecycle and approval outcomes.
4. Implement reporting APIs for filters by period, unit, equipment, status, and burned volume.
5. Implement CSV export.
6. Implement PDF export using a pragmatic library or template approach.
7. Document OpenAPI contracts.

### Deliverables
- reporting read model
- projection updaters
- report query APIs
- CSV and PDF export
- tests and documentation

### Non-Goals
- no BI integration
- no predictive analytics

### Acceptance Criteria
- reporting endpoints read only from `reporting` tables
- exports are usable and aligned with phase 1 needs
- reporting remains decoupled from transactional query coupling

### Testing Expectations
- integration tests for projection updates
- API tests for report filters
- export tests for at least one CSV and one PDF flow

### Required Summary File
- `docs/step-summaries/STEP-11-SUMMARY.md`

---

## Step 12 - Notification Module

### Objective
Implement email notifications for the key workflow moments.

### Scope
Notification domain only.

### Tasks
1. Create notification persistence only if needed for templates or delivery history.
2. Implement provider abstraction for email delivery.
3. Integrate MailHog-compatible local delivery configuration.
4. Consume internal domain events needed for notifications.
5. Send notifications for at least event submitted, sent back, approved, and rejected.
6. Add template strategy for phase 1 email content.
7. Document any direct APIs only if they are necessary.

### Deliverables
- email delivery provider abstraction
- event-driven notification triggering
- MailHog local integration
- tests and documentation where relevant

### Non-Goals
- no Teams integration
- no SMS
- no campaign or preference center

### Acceptance Criteria
- key workflow actions trigger observable emails locally
- notification logic is modular and extensible
- notification delivery does not force domain modules to embed email concerns directly

### Testing Expectations
- tests for template rendering
- tests for notification trigger selection logic
- integration coverage for local mail configuration where practical

### Required Summary File
- `docs/step-summaries/STEP-12-SUMMARY.md`

---

## Step 13 - API Hardening and Observability Baseline

### Objective
Standardize cross-cutting backend quality concerns after the core modules exist.

### Scope
Backend cross-cutting concerns only.

### Tasks
1. Implement the unified error response shape across the backend.
2. Ensure validation failures and business errors map to stable error codes.
3. Standardize structured logging.
4. Add correlation ID propagation through request handling and important internal event flows.
5. Deepen Actuator and readiness-related checks where appropriate.
6. Add Micrometer baseline metrics and any pragmatic tracing hooks.
7. Review OpenAPI exposure and security documentation for consistency.

### Deliverables
- consistent error handling
- structured logging baseline
- correlation ID support
- observability improvements
- documentation updates

### Non-Goals
- no full production observability stack deployment
- no over-engineered telemetry abstraction

### Acceptance Criteria
- backend modules expose consistent error payloads
- logs and correlation behavior are materially improved
- cross-cutting behavior no longer varies arbitrarily by endpoint or module

### Testing Expectations
- targeted integration tests for error handling and security error mapping
- smoke coverage for correlation ID behavior where practical

### Required Summary File
- `docs/step-summaries/STEP-13-SUMMARY.md`

---

## Step 14 - Frontend Authenticated Shell

### Objective
Implement the real authenticated frontend shell and session flow.

### Scope
Frontend auth, navigation, and shared app shell.

### Tasks
1. Implement login flow against the backend auth endpoints.
2. Implement token storage and refresh strategy appropriate for the chosen frontend architecture.
3. Add route protection and role-aware navigation.
4. Build the main authenticated layout and landing experience.
5. Add shared error and loading handling for authenticated data fetching.

### Deliverables
- working login UI
- authenticated shell
- route guards
- role-aware navigation baseline

### Non-Goals
- no detailed admin, event, workflow, or reporting screens yet

### Acceptance Criteria
- users can log in from the web app
- protected routes require authentication
- the shell is ready for domain screens without rework

### Testing Expectations
- component tests for login form and route guards
- smoke coverage for authenticated navigation

### Required Summary File
- `docs/step-summaries/STEP-14-SUMMARY.md`

---

## Step 15 - Frontend Administration and Catalog Flows

### Objective
Implement the admin-facing frontend flows for users and catalogs.

### Scope
Frontend administration and catalog screens only.

### Tasks
1. Build user management screens needed for phase 1.
2. Build catalog screens for units, equipment, and reasons.
3. Add forms, validation, list filters, and pagination handling.
4. Enforce role-aware UI behavior.
5. Connect the screens to backend APIs through the shared frontend data layer.

### Deliverables
- user admin screens
- catalog management screens
- validated forms and list views
- frontend test coverage

### Non-Goals
- no event registration UI yet
- no workflow dashboard yet

### Acceptance Criteria
- admins can manage users and catalog data through the web app
- form validation and list behavior are usable and consistent
- UI structure remains domain-oriented and maintainable

### Testing Expectations
- component tests for key forms and table interactions
- API interaction coverage through mocked or integrated tests where practical

### Required Summary File
- `docs/step-summaries/STEP-15-SUMMARY.md`

---

## Step 16 - Frontend Event Registration and Evidence Flows

### Objective
Implement the event registration experience end to end in the frontend.

### Scope
Event and attachment user flows only.

### Tasks
1. Build event list and event detail screens.
2. Build event create and update forms.
3. Add attachment upload UI and validation feedback.
4. Implement submit action from the UI.
5. Reflect status rules and editing constraints in the UX.

### Deliverables
- event registration UI
- evidence upload UI
- detail and list screens
- frontend test coverage

### Non-Goals
- no workflow approval screens yet
- no reporting dashboard yet

### Acceptance Criteria
- operators can create, update, and submit events from the UI
- attachment UX reflects the backend policy clearly
- the UI behaves consistently for allowed and disallowed actions

### Testing Expectations
- component tests for event form validation and submission behavior
- tests for attachment validation messaging and status-based UI constraints

### Required Summary File
- `docs/step-summaries/STEP-16-SUMMARY.md`

---

## Step 17 - Frontend Workflow, Reporting, and Audit Flows

### Objective
Implement the remaining phase 1 operational and compliance screens.

### Scope
Workflow, reporting, and audit screens.

### Tasks
1. Build workflow review screens and pending-item views.
2. Implement send-back, approve, and reject actions in the UI.
3. Build reporting screens with filters and export actions.
4. Build audit lookup screens for history inspection.
5. Ensure role-aware access and presentation across these areas.

### Deliverables
- workflow UI
- reporting UI with export triggers
- audit UI
- frontend test coverage

### Non-Goals
- no advanced analytics beyond phase 1 reporting
- no separate notification center unless already justified by prior backend behavior

### Acceptance Criteria
- supervisors and managers can complete workflow actions from the UI
- reports can be filtered and exported from the UI
- auditors can inspect history through the web app

### Testing Expectations
- component tests for workflow actions and reporting filters
- smoke coverage for core role-based navigation across the main screens

### Required Summary File
- `docs/step-summaries/STEP-17-SUMMARY.md`

---

## Step 18 - End-to-End Quality Hardening and MVP Validation

### Objective
Stabilize the full phase 1 MVP and validate that the product is coherent, testable, and documented.

### Scope
Final hardening only.

### Tasks
1. Review backend and frontend for consistency with the locked architecture.
2. Add missing tests for critical end-to-end behaviors.
3. Validate local developer startup and basic run instructions.
4. Close obvious API, UX, and validation gaps discovered during integration.
5. Ensure step summaries and documentation reflect the delivered repository state.
6. Add one pragmatic end-to-end or smoke flow covering authentication to core business action.

### Deliverables
- hardened MVP
- updated documentation
- final critical test coverage
- validated local execution path

### Non-Goals
- no phase 2 features
- no cloud deployment automation beyond what the earlier steps explicitly created

### Acceptance Criteria
- the repository can be run locally with the documented setup
- core phase 1 flows work together coherently
- the architecture remains modular and readable
- documentation and tests are aligned with the delivered codebase

### Testing Expectations
- run the relevant backend and frontend automated tests
- run at least one end-to-end or smoke validation path
- document anything intentionally deferred

### Required Summary File
- `docs/step-summaries/STEP-18-SUMMARY.md`

---

## Summary File Rule

After finishing a step, create or update:

- `docs/step-summaries/STEP-XX-SUMMARY.md`

Use this structure:

```md
# Step XX Summary

## What Was Implemented
- ...

## Main Decisions
- ...

## Main Files Created or Changed
- ...

## Main Classes, Functions, Endpoints, or Components
- ...

## Notes for the Next Step
- ...
```

If a step cannot be completed fully, the summary must state:

- what was completed
- what is blocked
- what remains to be done

---

## Definition of Done For Any Step

A step is only complete when:

- requested deliverables exist
- implementation matches the locked architecture
- relevant code builds
- required tests for the step pass when applicable
- no uncontrolled future-step scope was introduced
- the step status table was updated
- the summary file exists and is understandable
