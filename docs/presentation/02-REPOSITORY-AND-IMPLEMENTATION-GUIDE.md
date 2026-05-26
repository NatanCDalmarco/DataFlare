# Repository And Implementation Guide

## 1. Repository Structure

Top-level folders and files:

- `README.md`
  High-level repository explanation and the mandatory reading order for implementation AIs.
- `ARQUITETURA.md`
  Official architecture reference.
- `AI_REAMDME.md`
  Stable execution contract for coding agents.
- `IMPLEMENTATION_PLAN.md`
  The step-by-step delivery plan.
- `docs/`
  Supporting documentation, step summaries, and now the presentation pack.
- `apps/backend`
  The Spring Boot backend application.
- `apps/web`
  The React frontend application.
- `infra/docker`
  Local runtime definitions for PostgreSQL, MinIO, and MailHog.
- `infra/scripts`
  Reserved for helper scripts when needed later.
- `infra/observability`
  Reserved for observability assets when later steps introduce them.

## 2. What Each Main Folder Is Doing

### `apps/backend`

Holds the main backend application.

What is inside:

- `src/main/java/com/dataflare/...`: backend code organized by module
- `src/main/resources/application*.properties`: configuration by environment/profile
- `src/main/resources/db/migration`: Flyway migrations
- `src/test/java`: integration and smoke tests
- `pom.xml`: backend dependencies and build configuration
- `Dockerfile`: container build baseline for the backend

### `apps/web`

Holds the frontend application.

What is inside:

- `src/app`: shell, router, providers, theme, global app setup
- `src/features`: domain-oriented UI modules
- `src/shared`: shared UI and API helpers
- `package.json`: frontend dependencies and scripts

### `docs/step-summaries`

Holds per-step delivery summaries.

Why this matters:

- it gives a chronological implementation story
- it shows what each step changed and why
- it is useful for explaining project evolution without reading every source file

### `infra/docker`

Contains the local development runtime.

Files of interest:

- `compose.yml`
- `postgres/initdb/00-create-dataflare.sql`
- `README.md`

## 3. Backend Module Responsibilities In Practical Terms

### `identity`

Owns who the user is and what they are allowed to do.

Practical questions it answers:

- can this person log in?
- what roles do they have?
- what is the current authenticated user?
- can refresh tokens be rotated safely?

### `catalog`

Owns the reference data needed by the operational process.

Practical questions it answers:

- what units exist?
- what equipment is valid for a given unit?
- what reasons are available when describing an event?

### `event`

Owns the flaring event itself and its evidence metadata.

Practical questions it answers:

- what happened?
- when did it happen?
- where did it happen?
- how much was burned?
- what supporting evidence has been attached?

### `workflow`

Owns review and decision handling.

Practical questions it answers:

- has the event been submitted?
- is it under review?
- who can send it back, approve, or reject it?
- what decisions were taken and why?

### `audit`

Will own immutable traceability records.

Practical question it will answer:

- who did what, when, and to which aggregate?

### `reporting`

Will own reporting projections and exports.

Practical question it will answer:

- what trends, summaries, and filters are needed for operational and compliance reporting?

### `notification`

Will own email and future notification channel behavior.

Practical question it will answer:

- when should users be notified and through which delivery mechanism?

## 4. Backend Technical Patterns Already In Use

### Module boundaries

Modules do not directly depend on each other’s persistence implementation.

Instead they use:

- application facades
- domain events

This is one of the core professional strengths of the project.

### Flyway migrations

The backend uses versioned SQL migrations such as:

- `V001__platform_initialize_module_schemas.sql`
- `V010__identity_create_auth_tables.sql`
- `V020__catalog_create_reference_tables.sql`
- `V030__event_create_flaring_event_table.sql`
- `V031__event_create_attachment_tables.sql`
- `V040__workflow_create_tables.sql`

What this means in simple terms:

- the database evolves predictably
- changes are versioned
- a new environment can be created from scratch without manual schema work

### Error handling

The backend already uses a shared structured JSON error pattern.

Why that matters:

- frontend integration becomes more predictable
- failures are easier to debug
- the API feels more professional and consistent

### Security baseline

The backend already has:

- JWT authentication filter wiring
- role-based protection of protected endpoints
- stateless request handling
- auth endpoints for login, refresh, and current user

## 5. Frontend Current State

The frontend is still mostly foundational, not fully business-operational yet.

What is already there:

- app shell
- routing structure
- theme and design direction
- placeholder pages for all main feature areas
- HTTP client setup with bearer-token injection
- basic tests

What is not there yet:

- real authenticated shell behavior
- production-ready business forms
- connected admin, catalog, event, workflow, report, and audit screens

This is expected because the implementation plan schedules those items in Steps 14 to 17.

## 6. What Has Actually Been Delivered So Far

### Steps 01 to 04

These established the platform base:

- repository and local runtime scaffold
- Spring Boot backend skeleton
- React frontend scaffold
- authentication core

### Steps 05 to 09

These delivered the first meaningful business capabilities:

- user administration
- catalogs
- event registration
- attachment handling
- workflow review and decision logic

This means the backend already demonstrates real domain behavior, not just scaffolding.

## 7. Spot-Check Assessment Of Existing Step Summaries

The current Step 05 to Step 09 summaries are coherent and aligned with the implemented code structure.

Why they look reliable:

- the listed files exist in the workspace
- the described API areas match the module structure
- the described migrations match the actual migration files
- the described tests match the test classes present in the backend
- the workflow summary matches the implemented lifecycle already documented there

The main gap was not correctness in those summaries.

The main gap was missing summaries for Steps 01 to 04, which are now added.

## 8. Important Presentation Nuances

### Nuance 1: Canonical ports vs workspace ports

There are two layers of truth:

- architecture-level default ports used in planning docs
- workspace-specific local defaults currently stored in `.env.example`

Present it this way:

- architecture defines the intended shape
- environment variables define the local machine-friendly values

### Nuance 2: The frontend README is not a good project explainer yet

`apps/web/README.md` is still the generic Vite README.

So if someone studies the repository, direct them to the presentation pack and repository docs first.

### Nuance 3: The project is deliberately backend-ahead of frontend

This is normal and explainable:

- backend business flows have been implemented first
- frontend business screens are intentionally scheduled later

That is a sequencing decision, not an incompleteness problem in the architecture.

## 9. Good Ways To Explain The Current Technical Maturity

You can say:

- the project already has a strong backend domain foundation through workflow
- the next phase is to convert that backend capability into operational UI flows and supporting cross-cutting modules
- the architecture and repository structure were designed to make that continuation straightforward

## 10. Likely Questions You May Get

### “Why not microservices?”

Because the domain benefits from clear boundaries, but phase 1 does not benefit enough from distributed deployment to justify the operational complexity.

### “How do modules communicate?”

Through application-layer facades when an immediate answer is needed, and in-process domain events when secondary reactions like audit or reporting should stay decoupled.

### “How do you avoid tight coupling in one codebase?”

By organizing code by module and layer, forbidding cross-module repository access, and preserving schema ownership boundaries.

### “What is already working?”

Local infrastructure, backend platform setup, authentication, user administration, catalog management, event creation and submission, attachment upload, and workflow review transitions.

### “What is still pending?”

Audit, reporting, notifications, observability hardening, and the fully connected frontend experience.

## 11. Best Way To Study The Project Yourself

1. start with the briefing document
2. read the implementation plan
3. read the step summaries in order
4. only then inspect the backend and frontend source code
5. use AI tools to quiz you on architecture, modules, flow, and tradeoffs