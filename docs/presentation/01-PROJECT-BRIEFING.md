# DataFlare Project Briefing

## 1. What DataFlare Is

DataFlare is a corporate platform for registering, reviewing, approving, auditing, and analyzing gas flaring events in offshore operations.

In practical terms, it turns a scattered, manual, difficult-to-audit process into a structured internal system with:

- controlled event registration
- formal review and approval
- evidence attachment handling
- clear accountability
- reporting and auditability
- a clean data base for future analytics

## 2. The Business Problem It Solves

Before a system like this exists, organizations usually suffer from some combination of these problems:

- event data is spread across spreadsheets, emails, and informal records
- there is no consistent review path
- approvals are hard to prove later
- supporting evidence is easy to lose or overwrite
- reporting becomes manual and slow
- management cannot rely on the data for operational or compliance decisions

DataFlare exists to solve exactly that.

## 3. The Main Product Idea In One Sentence

An operator records a flaring event, attaches evidence, submits it for review, authorized reviewers decide on it, and the system preserves the full operational and compliance trail.

## 4. Why The Architecture Matters

The most important technical decision in this repository is that DataFlare is being built as a **modular monolith**, not as microservices.

That means:

- there is one backend application
- there is one frontend application
- the backend is internally divided into clear modules
- the modules are separated by code and responsibility, not by network boundaries

This was chosen because it gives strong structure without the cost and complexity of distributed systems too early.

## 5. Why A Modular Monolith Was Chosen

This is one of the most important points to explain in a presentation.

The project has multiple business domains, but phase 1 does not need the operational complexity of microservices.

The modular monolith gives these benefits:

- easier development and debugging
- simpler local setup
- faster delivery for an MVP
- cleaner learning path for the team
- good internal separation of concerns
- a future path to extract modules later if scale or organizational needs justify it

This is a professional choice, not a shortcut.

## 6. High-Level System Structure

The repository has two product applications:

- `apps/backend`: Spring Boot backend
- `apps/web`: React frontend

The local runtime also includes:

- PostgreSQL: main relational database
- MinIO: local object storage for attachments
- MailHog: local email capture for notification testing

## 7. Backend Main Modules

The backend is organized under the root package `com.dataflare`.

Main business modules:

- `identity`: authentication, roles, users, refresh tokens
- `catalog`: reference data such as units, equipment, and reasons
- `event`: flaring event registration and attachment metadata
- `workflow`: review, send-back, approve, reject behavior
- `audit`: immutable audit records and query support
- `reporting`: reporting projections and export logic
- `notification`: email notification triggering and delivery abstraction

Cross-cutting modules:

- `platform`: security, OpenAPI, configuration, exception handling, web config
- `shared`: small generic technical utilities or stable primitives

## 8. Backend Layering Model

Each business module follows the same internal structure:

- `api`: controllers and HTTP request/response DTOs
- `application`: use cases, orchestration, facades, transaction boundaries
- `domain`: business rules, state concepts, domain events, repository ports
- `infrastructure`: JPA repositories, persistence entities, storage adapters, technical implementations

This matters because it keeps business rules out of controllers and avoids random coupling between modules.

## 9. Data Strategy

There is one PostgreSQL database named `dataflare`.

Inside it, each module has its own schema:

- `identity`
- `catalog`
- `event`
- `workflow`
- `audit`
- `reporting`
- `notification`

Important rule:

- modules do not directly depend on each other’s tables through repositories

Cross-module references are stored as IDs, and collaboration happens through application-layer calls or internal events.

## 10. Internal Integration Strategy

Inside the monolith, modules collaborate in two ways:

- direct application-facade calls when an immediate answer is needed
- in-process domain events when another module should react without tight coupling

Examples:

- event creation can validate catalog references by calling a catalog facade
- audit, reporting, and notification can react to event or workflow domain events after the main transaction

## 11. Authentication And Authorization

Phase 1 uses internal JWT authentication with refresh tokens.

Main roles:

- `ADMIN`
- `OPERATOR`
- `SUPERVISOR`
- `MANAGER`
- `AUDITOR`

Role intent:

- `ADMIN`: system and user administration
- `OPERATOR`: create and maintain event submissions
- `SUPERVISOR`: review and send back items when correction is needed
- `MANAGER`: approve or reject final decisions
- `AUDITOR`: inspect history and evidence trails

## 12. Main Business Flow

The core operational flow currently looks like this:

1. an authenticated operator creates a flaring event
2. the operator can update the event while it is editable
3. the operator uploads evidence attachments
4. the operator submits the event
5. workflow begins and authorized reviewers act on it
6. the system keeps decision history and attachment history
7. later modules will consume these transitions for audit, reporting, and notifications

Implemented workflow lifecycle baseline:

- `DRAFT -> SUBMITTED -> UNDER_REVIEW -> APPROVED`
- `DRAFT -> SUBMITTED -> UNDER_REVIEW -> REJECTED`
- `DRAFT -> SUBMITTED -> UNDER_REVIEW -> SENT_BACK -> SUBMITTED`

## 13. Main Technologies And Why They Matter

This section explains what each major technology is useful for without going too deep into vendor-level details.

### Backend

- **Java 21**
  Modern LTS language level for strong tooling, maintainability, and enterprise readiness.
- **Spring Boot 3.3.x**
  Provides the application framework, dependency injection, web layer, configuration model, and operational support.
- **Spring Security**
  Handles authentication and authorization plumbing.
- **Spring Data JPA**
  Simplifies persistence and repository implementation for relational data.
- **Flyway**
  Manages database schema evolution through versioned migrations.
- **PostgreSQL**
  The transactional system of record.
- **springdoc-openapi**
  Generates API documentation from code annotations.
- **MinIO**
  Provides S3-like object storage locally for file attachments.

### Frontend

- **React 19**
  UI framework used to build the web application.
- **TypeScript**
  Adds type safety and improves maintainability.
- **Vite**
  Fast frontend dev/build tooling.
- **Material UI**
  Component library used for consistent UI building blocks.
- **React Router**
  Manages application routes and page navigation.
- **TanStack Query**
  Will manage backend data fetching and caching cleanly.
- **React Hook Form + Zod**
  Will support structured form handling and validation.
- **Recharts**
  Will support dashboard and reporting visualizations later.

## 14. Current Project Status

At the time of this briefing:

- Steps 01 through 09 are complete
- Steps 10 through 18 are not yet started

That means the project already has:

- local infrastructure
- backend platform skeleton
- frontend foundation
- authentication
- user administration
- catalog management
- event registration
- attachment handling
- workflow review logic

Still pending:

- audit module
- reporting module
- notification module
- observability hardening
- real authenticated frontend flows
- end-to-end polish and MVP hardening

## 15. What Is Most Important To Communicate In A Presentation

If you need a short but strong explanation, focus on these points:

1. the project solves a real operational and compliance workflow problem
2. the architecture is intentionally a modular monolith to balance structure and delivery speed
3. the backend is organized by business module with strict boundaries
4. the system already supports key backend business flows through Step 09
5. the design leaves room for future extraction or cloud evolution later without overbuilding now

## 16. Main Talking Points For A Demo Or Interview-Style Presentation

You can explain the project in this order:

1. problem: manual and fragmented gas flaring records are hard to control and audit
2. solution: a structured internal platform for registration, review, evidence, and reporting
3. architecture: modular monolith with one backend and one frontend
4. domain model: identity, catalog, event, workflow, audit, reporting, notification
5. implementation progress: Steps 01 to 09 are already complete on the backend foundation side
6. next evolution: audit, reporting, notifications, then frontend operational screens

## 17. One Important Nuance About Local Ports

The architecture documents describe canonical ports like `8080` and `3000`, but the current workspace uses `.env.example` values like `38080` and `33100`.

Explain this simply:

- the architecture defines the intended shape
- the workspace uses environment-driven local defaults to avoid port conflicts during development

That is an implementation detail, not a change in product architecture.