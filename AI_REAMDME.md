# AI_REAMDME.md

## Purpose

This file is the stable execution contract for coding agents working in this repository.

The filename typo is intentionally preserved for compatibility with existing prompts and repository references.

If you are asked to implement any step, read these files in this exact order:

1. README.md
2. ARQUITETURA.md
3. AI_REAMDME.md
4. docs/MODULE_BOUNDARIES.md
5. IMPLEMENTATION_PLAN.md

Do not start coding before reading all five.

---

## Product Summary

DataFlare is a corporate platform for registering, reviewing, approving, auditing, and analyzing gas flaring events in offshore operations.

The system must solve these business needs:

- replace fragmented manual records
- standardize event registration
- enforce role-based review and approval
- preserve audit trail and evidence
- generate compliance and management reports
- create structured data for future analytics

---

## Locked Architecture Decisions

### System topology
- The official architecture is a modular monolith.
- There is exactly one backend application in `apps/backend`.
- There is exactly one frontend application in `apps/web`.
- Do not reintroduce API Gateway or multiple backend services.

### Backend stack
- Language: Java 21.
- Framework: Spring Boot 3.3.x using the latest stable patch within the 3.3 line.
- Build tool: Maven with Maven Wrapper (`mvnw`).
- API style: REST + JSON.
- API documentation: springdoc-openapi.
- Validation: Jakarta Bean Validation.
- Persistence: Spring Data JPA + PostgreSQL.
- Migration tool: Flyway.
- Boilerplate reduction: Lombok is allowed and recommended where it reduces noise without obscuring behavior.
- Observability baseline: Actuator, Micrometer, structured logging, correlation ID support.

### Frontend stack
- Language: TypeScript.
- Framework: React 19.
- Bundler: Vite.
- UI library: Material UI.
- Routing: React Router.
- Async server state: TanStack Query.
- Forms and validation: React Hook Form + Zod.
- Charting: Recharts.

### Storage and integrations
- Database: one PostgreSQL database named `dataflare`.
- Database ownership model: one schema per module.
- Local object storage: MinIO.
- Cloud object storage target: Azure Blob Storage.
- Local email sink: MailHog.
- Phase 1 internal integration style: application service calls and in-process domain events.
- Do not introduce RabbitMQ in phase 1.

### Authentication and authorization
- Authentication in phase 1: internal JWT + refresh token.
- Required roles in phase 1: `ADMIN`, `OPERATOR`, `SUPERVISOR`, `MANAGER`, `AUDITOR`.
- SSO is future work and not part of phase 1.

### Reporting and notifications
- Reports in phase 1 are generated inside the product.
- Required export formats: CSV and PDF.
- Reporting must use its own read model in the `reporting` schema.
- Notification channel in phase 1: email only.
- Notification code must be extensible for future channels.

### Attachments and evidence
- Bucket name for local development: `dataflare-attachments`.
- Allowed file types: PDF, PNG, JPG, JPEG, XLSX, CSV.
- Maximum file size: 20 MB.
- Attachments must not be overwritten.
- New version means a new object and a new metadata record.
- Do not physically delete event history or attachment objects in phase 1.

---

## Official Repository Structure

The implementation must converge to this structure:

```text
/
|-- README.md
|-- ARQUITETURA.md
|-- AI_REAMDME.md
|-- IMPLEMENTATION_PLAN.md
|-- .env.example
|-- apps/
|   |-- backend/
|   |-- web/
|-- docs/
|   |-- ARCHITECTURE_ALIGNMENT.md
|   |-- LOCAL_SETUP.md
|   |-- MODULE_BOUNDARIES.md
|   |-- step-summaries/
|-- infra/
|   |-- docker/
|   |-- scripts/
|   |-- observability/
```

Do not create `apps/api-gateway`, `apps/identity-service`, or any other microservice directories.

---

## Backend Internal Design Rules

### Official package convention
The backend root package is:

- `com.dataflare`

Modules must live under:

- `com.dataflare.identity`
- `com.dataflare.catalog`
- `com.dataflare.event`
- `com.dataflare.workflow`
- `com.dataflare.audit`
- `com.dataflare.reporting`
- `com.dataflare.notification`
- `com.dataflare.platform`
- `com.dataflare.shared`

### Official layer convention per business module
Every business module follows this structure:

- `api`
- `application`
- `domain`
- `infrastructure`

Meaning:

- `api`: controllers and HTTP DTOs
- `application`: use cases, facades, orchestration, transactions
- `domain`: business rules, entities, value objects, repository ports, domain events
- `infrastructure`: JPA repositories, external adapters, event listeners, technical implementations

### Dependency rules
- `api` may depend on `application`.
- `application` may depend on its own `domain` and on other modules only through published application facades.
- `domain` must not depend on other modules' infrastructure or API packages.
- `infrastructure` implements ports and adapters; it must not become a second application layer.
- Cross-module persistence access is forbidden.
- Shared code is allowed only for generic technical concerns or stable generic primitives.
- If a shared abstraction exists only to avoid a small amount of duplication, do not create it.

---

## Database Rules

- Use one PostgreSQL database: `dataflare`.
- Use one schema per module:
  - `identity`
  - `catalog`
  - `event`
  - `workflow`
  - `audit`
  - `reporting`
  - `notification`
- A module owns its schema objects.
- Do not create cross-schema foreign keys between modules.
- Cross-module references are stored as IDs.
- Reporting reads from `reporting` schema tables only.
- Audit reads from `audit` schema tables only.

---

## API Rules

- All external endpoints must be under `/api/v1`.
- Use pluralized, explicit resource names where practical.
- Document contracts with springdoc-openapi.
- Return structured JSON errors.
- Use pagination and filters for list endpoints that can grow materially.

Required backend endpoint areas in phase 1:

- auth
- users
- catalog
- events
- workflows
- audit
- reports

---

## Error Handling Rules

Use this shape for backend error responses:

```json
{
  "timestamp": "2026-01-01T00:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "code": "VALIDATION_ERROR",
  "message": "Human-readable description",
  "details": []
}
```

Rules:

- keep error codes stable
- validate input at API boundary
- validate critical business rules again in the application/domain boundary
- do not leak stack traces or internal implementation details

---

## Security Rules

- Authentication is required for protected endpoints.
- Authorization must be explicit for business actions.
- Preserve actor identity for audit records.
- Password hashing is mandatory.
- Refresh tokens must be stored intentionally, not improvised.
- Do not add SSO, MFA, or external identity provider integration in phase 1.

---

## Observability Rules

Every backend step should converge toward:

- structured JSON logs
- correlation ID support
- actuator health endpoint
- Micrometer metrics
- OpenAPI exposure in non-production profiles as appropriate

Basic plumbing early is acceptable. Overbuilding observability before core behavior exists is not.

---

## Testing Rules

Every meaningful step must add or update tests.

### Backend minimum
- unit tests for meaningful domain and application behavior
- integration tests for persistence and HTTP endpoints when behavior becomes real
- Testcontainers for PostgreSQL and MinIO flows when the step needs real integration coverage

### Frontend minimum
- component tests for important forms, route guards, and domain screens
- smoke coverage for key authenticated flows later in the plan

### Quality rule
- do not leave business behavior completely untested

---

## Local Development Ports

Use these defaults unless a specific step says otherwise:

- backend: `8080`
- web: `3000`
- PostgreSQL: `5432`
- MinIO API: `9000`
- MinIO console: `9001`
- MailHog SMTP: `1025`
- MailHog UI: `8025`

---

## Things You Must Not Do

- Do not reintroduce microservices or an API Gateway.
- Do not create multiple backend applications.
- Do not create a database per module or per feature.
- Do not let reporting query event or workflow tables directly for report APIs.
- Do not add RabbitMQ in phase 1.
- Do not add SSO in phase 1.
- Do not add Kubernetes in phase 1.
- Do not create multiple frontend apps.
- Do not physically delete event history or attachment objects in phase 1.
- Do not silently implement future plan steps.

---

## Step Execution Protocol

If you are asked to implement step X of IMPLEMENTATION_PLAN.md, you must:

1. Read README.md.
2. Read ARQUITETURA.md.
3. Read AI_REAMDME.md.
4. Read docs/MODULE_BOUNDARIES.md.
5. Read IMPLEMENTATION_PLAN.md.
6. Locate step X carefully.
7. Implement only step X, plus minimal fixes needed to keep the repository coherent.
8. Update the step status table when the step is complete.
9. Create or update `docs/step-summaries/STEP-XX-SUMMARY.md`.
10. Keep the implementation aligned with the locked architecture.

---

## Definition of Done For A Step

A step is only complete when all of the following are true:

- the requested deliverables exist
- the implementation matches the locked architecture
- the relevant project part builds
- required tests for the step pass, when tests are part of the step
- no uncontrolled scope creep into future steps occurred
- IMPLEMENTATION_PLAN.md reflects the updated status
- the step summary file exists and is understandable by a non-expert
