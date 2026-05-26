# DataFlare

DataFlare is a platform to register, review, approve, audit, and analyze gas flaring events in offshore operations.

The repository is intentionally prepared for AI-assisted, step-by-step implementation. The authoritative architecture for this repository is now a modular monolith, not microservices.

## Mandatory Reading Order For Coding AIs

Before implementing any step, read these files in this exact order:

1. README.md
2. ARQUITETURA.md
3. AI_REAMDME.md
4. docs/MODULE_BOUNDARIES.md
5. IMPLEMENTATION_PLAN.md

Do not start coding before reading all five.

## Execution Rule For Coding AIs

When the human says something like "Read the project files and implement step X of IMPLEMENTATION_PLAN.md", the coding AI must:

1. Read the five files above in order.
2. Locate step X in IMPLEMENTATION_PLAN.md.
3. Implement only that step, plus minimal fixes required to keep the repository consistent.
4. Avoid silently implementing future steps.
5. Update the step status table in IMPLEMENTATION_PLAN.md when the step is complete.
6. Create or update the required summary file in docs/step-summaries/.

Required summary file format:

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

## Official Implementation Direction

- System topology: modular monolith
- Backend: one Java 21 Spring Boot application in apps/backend
- Frontend: one React 19 + TypeScript + Vite application in apps/web
- Database: one PostgreSQL database with schema ownership by module
- Attachments: MinIO locally, Azure Blob Storage later
- Authentication in phase 1: internal JWT + refresh token
- Notifications in phase 1: email via MailHog locally, provider abstraction for future SMTP/cloud delivery
- Internal integration inside the monolith: application services and in-process domain events after commit

## Repository Target Structure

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

## Human Quick Start

Before asking a coding AI to begin implementation work, install the prerequisites described in docs/LOCAL_SETUP.md.

For the current runnable MVP, use docs/LOCAL_RUNBOOK.md to:

- start local infrastructure
- start the backend and frontend
- verify health and OpenAPI endpoints
- run the repository smoke flow

For a stakeholder-facing walkthrough, demo accounts, role access matrix, and presentation script, use docs/GUIA_DE_USO_E_APRESENTACAO.md.

An alternate premium frontend also lives in apps/web-glass. The canonical baseline remains apps/web, while apps/web-glass is a side-by-side glass UI variant that reuses the same backend and route contract on a separate port.

## Project Goals

The phase 1 product must support:

- authentication and authorization
- user administration
- unit, equipment, and reason catalogs
- event registration
- attachment and evidence management
- approval workflow
- audit trail
- reporting and export
- notifications
- structured data for future analytics

## Superseded Direction

Any prior repository guidance that assumed API Gateway, multiple backend services, database-per-service, or RabbitMQ-based cross-service communication is obsolete for this repository state and must not be used as implementation guidance.
