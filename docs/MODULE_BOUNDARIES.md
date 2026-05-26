# Module Boundaries

## Purpose

This document defines the official backend module boundaries, responsibilities, package layout, and allowed dependencies.

It is operational guidance for coding agents. If code structure conflicts with this document, this document wins.

## 1. Backend Module Map

The backend contains these modules:

- `platform`
- `shared`
- `identity`
- `catalog`
- `event`
- `workflow`
- `audit`
- `reporting`
- `notification`

## 2. Package Layout

Official root package:

```text
com.dataflare
```

Expected package layout:

```text
com.dataflare
  platform
  shared
  identity
    api
    application
    domain
    infrastructure
  catalog
    api
    application
    domain
    infrastructure
  event
    api
    application
    domain
    infrastructure
  workflow
    api
    application
    domain
    infrastructure
  audit
    api
    application
    domain
    infrastructure
  reporting
    api
    application
    domain
    infrastructure
  notification
    api
    application
    domain
    infrastructure
```

## 3. Role Of `platform`

`platform` owns cross-cutting application configuration, such as:

- Spring Boot application bootstrap
- security configuration
- JWT filters and support wiring
- OpenAPI configuration
- global exception handler
- Jackson configuration
- observability plumbing
- common web configuration

`platform` is not a dumping ground for domain logic.

## 4. Role Of `shared`

`shared` is intentionally small.

Allowed content:

- generic identifiers if truly cross-domain and stable
- generic result wrappers only if justified
- time or pagination primitives if they are domain-neutral
- technical utilities that would otherwise be repeated mechanically

Not allowed in `shared`:

- business services
- business enums spanning unrelated modules
- repository abstractions for multiple modules
- generic base entity hierarchies created only for style

## 5. Module Responsibilities

## 5.1 Identity

Owns:

- users
- roles
- refresh tokens
- password policy enforcement for phase 1
- current-user retrieval

Publishes:

- authenticated identity information
- user lookup services needed by other modules

## 5.2 Catalog

Owns:

- operational units
- equipment
- reason catalogs

Publishes:

- application services for validating or querying reference data

## 5.3 Event

Owns:

- flaring event aggregate
- attachment metadata
- event create/update/submit behavior
- attachment validation rules
- storage coordination port

Publishes domain events such as:

- event created
- event updated
- event submitted
- attachment registered

## 5.4 Workflow

Owns:

- workflow instance state
- decision history
- send-back, approve, reject transitions
- role-aware transition policy

Publishes domain events such as:

- workflow sent back
- workflow approved
- workflow rejected

## 5.5 Audit

Owns:

- audit record persistence
- audit search and retrieval APIs

Consumes internal domain events from other modules.

## 5.6 Reporting

Owns:

- reporting projection tables
- report filters and queries
- CSV export
- PDF export

Consumes internal domain events and updates only its own projection tables.

## 5.7 Notification

Owns:

- notification template strategy
- email delivery provider abstraction
- notification triggering logic
- optional delivery log

Consumes internal domain events and resolves recipients using application-layer collaboration.

## 6. Allowed Dependency Rules

The following rules are mandatory:

- Controllers depend on their own module's application services.
- Application services may call another module's application facade when immediate synchronous collaboration is required.
- Domain code must not call another module's repository or infrastructure classes.
- Infrastructure may depend on Spring, JPA, storage SDKs, or mail libraries, but not on other modules' infrastructure packages.
- Audit, reporting, and notification should prefer consuming domain events over reaching directly into other modules' repositories.

## 7. Preferred Collaboration Patterns

Use these patterns in this order:

### Pattern 1: application facade call
Use when:

- a command needs an immediate answer
- validation is required inside the same request flow
- consistency is simpler with direct orchestration

Examples:

- event creation validating catalog references
- workflow action resolving actor information

### Pattern 2: in-process domain event after commit
Use when:

- the source module should stay decoupled from secondary behaviors
- audit, reporting, or notification should react without bloating the main transaction script

Examples:

- after event submission, create audit record and update reporting projection
- after workflow approval, update reporting and trigger email notification

## 8. Database Ownership By Module

Schemas:

- `identity`
- `catalog`
- `event`
- `workflow`
- `audit`
- `reporting`
- `notification`

Guidelines:

- use schema-qualified table names in migrations when helpful for clarity
- keep module table names readable and explicit
- avoid cross-module foreign keys
- use IDs and application logic for cross-module consistency

## 9. Reporting Rule

The reporting module must not expose queries that directly join event and workflow transactional tables for runtime report endpoints.

Instead:

- consume internal events
- maintain projection tables in `reporting`
- serve reports from those tables

## 10. Audit Rule

Audit is not an afterthought logger.

Audit records must capture at least:

- action type
- source module
- aggregate type
- aggregate ID
- actor ID when available
- correlation ID when available
- event timestamp
- payload snapshot or relevant details required for traceability

## 11. Attachment Rule

Only the Event module owns attachment metadata and storage orchestration.

Other modules may reference attachment IDs or event IDs, but they must not create or mutate attachment records directly.

## 12. Extraction Readiness Rule

If a module is designed in a way that would make future extraction impossible without rewriting core business logic, the design is wrong.

The goal is not premature microservices, but clean seams.
