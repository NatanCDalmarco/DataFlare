# DataFlare Architecture

## 1. Purpose

This document is the official architecture reference for DataFlare.

It defines the locked implementation direction for phase 1 and replaces the earlier microservices-first interpretation. The goal is a professional, maintainable, and execution-ready architecture that reduces accidental complexity without reducing engineering quality.

## 2. Executive Decision

### Chosen architecture

DataFlare will be implemented as:

- one backend application
- one frontend application
- a modular monolith backend
- a separate web frontend
- a single PostgreSQL database with schema ownership by module
- local object storage via MinIO
- local email capture via MailHog

### Why this architecture was chosen

DataFlare has clear business domains, but phase 1 does not benefit enough from distributed deployment to justify microservices complexity.

A modular monolith is the best fit for the current stage because it:

- keeps domain boundaries explicit
- reduces infrastructure, debugging, and deployment overhead
- supports fast implementation without architectural drift
- is easier for the human author to study incrementally
- preserves a credible future path for selective service extraction later

### What was rejected

The repository no longer targets:

- API Gateway as a separate application
- separate backend services per domain
- database-per-service
- RabbitMQ as a mandatory phase 1 integration mechanism

Those choices are intentionally superseded for this repository.

## 3. System Context

DataFlare is a corporate platform for registering, reviewing, approving, auditing, and analyzing gas flaring events in offshore operations.

The system must:

- standardize event registration
- enforce role-aware approval flow
- preserve evidence and historical traceability
- support compliance reporting and management analysis
- provide reliable structured data for future analytics

## 4. Topology

## 4.1 Applications

The repository contains two product applications:

1. `apps/backend` — one Spring Boot backend
2. `apps/web` — one React frontend

## 4.2 Local runtime dependencies

Phase 1 local development depends on:

- PostgreSQL
- MinIO
- MailHog

No message broker is required for phase 1 implementation of this repository.

## 5. Backend Architecture Style

## 5.1 Official internal style

The backend uses package-by-module with consistent internal layers.

Each business module owns its own:

- API contracts
- application services and use cases
- domain model
- persistence and external integration code

The official package structure is:

```text
com.dataflare
  platform
  shared
  identity
  catalog
  event
  workflow
  audit
  reporting
  notification
```

Inside each business module, the standard internal structure is:

```text
<module>
  api
  application
  domain
  infrastructure
```

### Layer responsibilities

- `api`: REST controllers, request DTOs, response DTOs, endpoint-specific validation
- `application`: use cases, transaction boundaries, orchestration, module facades, command/query services
- `domain`: entities, value objects, domain services, business rules, domain events, repository ports
- `infrastructure`: JPA entities and repositories, storage adapters, mail adapters, Spring listeners, technical implementations

### Cross-cutting packages

- `platform`: bootstrapping, security configuration, OpenAPI configuration, exception translation, Jackson setup, observability plumbing
- `shared`: very small shared kernel for generic primitives and utilities that are truly cross-domain and not business-specific

## 5.2 Modularity rules

The backend must remain modular by rule, not by intention only.

Mandatory rules:

- One module must not read another module's database tables directly through repositories.
- One module must not depend on another module's infrastructure package.
- Cross-module calls happen through application-layer facades or through in-process domain events.
- Domain entities from one module must not be reused as domain entities in another module.
- Shared code is allowed only for technical cross-cutting concerns or generic primitives.
- Business logic duplication is preferable to creating an oversized shared library.

## 6. Business Modules

## 6.1 Identity

Responsibilities:

- authentication
- JWT issuance and refresh
- user lifecycle and status
- role assignment
- current-user lookup
- authorization helpers used by other modules

## 6.2 Catalog

Responsibilities:

- operational units
- equipment
- reason catalogs
- reference data needed by event registration

## 6.3 Event

Responsibilities:

- flaring event registration
- event update rules
- event submission
- attachment metadata ownership
- storage coordination through a storage port

## 6.4 Workflow

Responsibilities:

- review lifecycle
- send-back, approve, and reject actions
- decision history
- role-aware transition rules

## 6.5 Audit

Responsibilities:

- immutable audit records for important actions
- query APIs for evidence and compliance review
- correlation and actor traceability

## 6.6 Reporting

Responsibilities:

- reporting read model
- dashboard queries
- CSV and PDF export
- module-owned projection tables optimized for filters and summaries

## 6.7 Notification

Responsibilities:

- email composition and delivery
- notification templates or template strategy
- delivery log if implemented
- extensible provider abstraction for future channels

## 7. Data Architecture

## 7.1 Database strategy

Phase 1 uses one PostgreSQL database named `dataflare`.

The database is divided into module-owned schemas:

- `identity`
- `catalog`
- `event`
- `workflow`
- `audit`
- `reporting`
- `notification`

Rules:

- Each module owns its schema objects.
- Reporting reads from its own projection tables, not from event or workflow tables at query time.
- Audit stores its own records in the audit schema.
- No module uses foreign keys into another module's schema.
- Cross-module references are stored as IDs and synchronized by application logic or internal events.

## 7.2 Migrations

- The backend uses Flyway.
- Migrations must be organized so ownership remains obvious by module.
- Schema creation belongs in migrations, not in manual DBA steps for local development.

## 8. Internal Integration Strategy

Phase 1 uses two mechanisms inside the monolith:

1. direct application-service calls when immediate validation or orchestration is required
2. in-process domain events handled after transaction commit when decoupling is beneficial

Use in-process events for:

- audit record creation
- reporting projection updates
- notification triggering

Do not introduce RabbitMQ in phase 1 unless the human explicitly changes the architecture later.

## 9. API Design

External APIs must follow these rules:

- all endpoints under `/api/v1`
- JSON request and response bodies unless exporting files
- OpenAPI documentation generated from code
- stable and explicit error codes
- pagination for list endpoints where result growth is expected

Suggested endpoint families:

- `/api/v1/auth/*`
- `/api/v1/users/*`
- `/api/v1/catalog/*`
- `/api/v1/events/*`
- `/api/v1/workflows/*`
- `/api/v1/audit/*`
- `/api/v1/reports/*`
- `/api/v1/notifications/*` only if a direct UI-facing endpoint is needed

## 10. Error Handling Strategy

All backend errors must converge to one structured payload shape:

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

- validation errors must be readable and stable
- business rule errors must use explicit domain error codes
- internal exceptions must not leak stack traces or implementation details

## 11. Security Architecture

Phase 1 security is internal authentication with JWT and refresh token support.

Rules:

- roles required in phase 1: `ADMIN`, `OPERATOR`, `SUPERVISOR`, `MANAGER`, `AUDITOR`
- password hashing is mandatory
- authorization must be enforced intentionally, not only authentication
- security context must preserve user identity for audit trail usage
- role checks must be explicit in application behavior

## 12. Attachment Strategy

Attachments are owned by the Event module.

Rules:

- local storage target: MinIO bucket `dataflare-attachments`
- cloud evolution target: Azure Blob Storage
- allowed file types in phase 1: PDF, PNG, JPG, JPEG, XLSX, CSV
- maximum file size in phase 1: 20 MB
- attachment overwrite is not allowed
- a new version means a new object and a new metadata record
- physical deletion is out of scope for phase 1

## 13. Notification Strategy

Phase 1 notification behavior is email only.

Design decision:

- notification triggering starts from internal domain events
- delivery is implemented behind a provider port
- local development uses MailHog
- future channels can be added without redesigning the module boundary

## 14. Reporting Strategy

Reporting is a module, not a direct SQL view over all domain tables.

Rules:

- the reporting module owns projection tables in the `reporting` schema
- projections are updated from internal domain events or explicit application synchronization points
- reporting endpoints query the reporting schema only
- CSV and PDF exports are generated inside the backend

## 15. Observability Baseline

Phase 1 baseline:

- structured JSON logs
- correlation ID support
- health endpoint
- readiness mindset for infrastructure-dependent checks
- Micrometer metrics
- OpenTelemetry-ready hooks where practical

The observability baseline must be introduced early, but not overbuilt before functional behavior exists.

## 16. Testing Strategy

Backend:

- unit tests for meaningful domain rules and application services
- integration tests for repository behavior and HTTP endpoints
- Testcontainers for PostgreSQL and MinIO-dependent integration flows when the step makes them relevant

Frontend:

- component tests for important forms, tables, and route guards
- smoke coverage for core authenticated flows once the UI exists

General rule:

- do not add business behavior without at least targeted automated tests

## 17. Local Development Model

The expected local runtime is:

- Spring Boot backend on port `8080`
- React frontend on port `3000`
- PostgreSQL on port `5432`
- MinIO API on port `9000`
- MinIO console on port `9001`
- MailHog SMTP on port `1025`
- MailHog UI on port `8025`

## 18. Future Extraction Path

If the system later requires service extraction, the recommended candidates are:

1. notification
2. reporting
3. identity
4. workflow

Extraction should happen only after the modular monolith has stable module boundaries, tests, and operational evidence that separation is justified.

## 19. Locked Decisions

The following decisions are locked unless the human explicitly requests an architectural revision:

- modular monolith backend
- one backend application in `apps/backend`
- one frontend application in `apps/web`
- package-by-module with internal layered structure
- one PostgreSQL database with schema ownership by module
- in-process domain events instead of RabbitMQ for phase 1
- MinIO locally and Azure Blob later for attachments
- MailHog locally for email testing
- JWT authentication in phase 1
- OpenAPI for backend contract documentation
