# Backend Notes

## Purpose

This directory contains the Step 02 Spring Boot backend scaffold for DataFlare.

## Stack Baseline

- Java 21
- Spring Boot 3.3.12
- Maven Wrapper
- Spring Web, Security, Data JPA, Validation, Actuator
- Flyway and PostgreSQL
- springdoc-openapi

## Local Run

From this directory:

```powershell
.\mvnw spring-boot:run "-Dspring-boot.run.profiles=local"
```

The local profile expects the repository root runtime stack from `infra/docker/compose.yml` and reads its port and datasource values from environment variables.

For the full Windows PowerShell startup sequence, including infrastructure, frontend, health checks, and smoke validation, use `docs/LOCAL_RUNBOOK.md` from the repository root.

## Step 04 Local Auth Baseline

The local and test profiles seed one admin user when it does not already exist:

- email: `admin@dataflare.local`
- password: `DataflareAdmin123!`

When the backend runs with the `local` profile, it also applies a demo SQL dataset for manual walkthroughs. The local demo users are:

- operator: `operator@dataflare.local` / `Operator123!`
- supervisor: `supervisor@dataflare.local` / `Supervisor123!`
- manager: `manager@dataflare.local` / `Manager123!`
- auditor: `auditor@dataflare.local` / `Auditor123!`

The same local demo seed also provisions catalog entries, six flaring events across every lifecycle status, workflow history, reporting rows, and audit trail samples.

Phase 1 authentication endpoints:

- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `GET /api/v1/auth/me`

## Flyway Naming Convention

Use the pattern below for backend migrations:

```text
V{NNN}__{module}_{description}.sql
```

Examples:

- `V001__platform_initialize_module_schemas.sql`
- `V010__identity_create_user_tables.sql`
- `V020__catalog_create_unit_tables.sql`

Keep migrations flat under `src/main/resources/db/migration` and make module ownership obvious in the filename.

## Local CORS Baseline

The local profile allows frontend development origins derived from the configured `WEB_PORT` value in `.env`, plus the optional `WEB_GLASS_PORT` value for the parallel glass frontend.