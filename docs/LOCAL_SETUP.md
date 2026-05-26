# Local Setup

## Purpose

This document tells the human what must be installed or configured before asking a coding AI to start implementation steps.

This document covers prerequisites and baseline local runtime setup.

The repository now also contains a runnable phase 1 MVP. After completing the prerequisites and infrastructure steps below, use `docs/LOCAL_RUNBOOK.md` for the validated backend, frontend, health-check, and smoke-test command sequence.

## Required Software

Install these tools before starting Step 1:

- Java 21 JDK
- Node.js current LTS (`22.x` or newer LTS such as `24.x`)
- Docker Desktop, Podman, or equivalent container engine with Compose-compatible support
- Git
- VS Code

## Recommended Verification Commands

Run these commands manually to confirm the environment:

```powershell
java -version
node -v
npm -v
podman version
podman compose version
git --version
```

Expected direction:

- Java should report version 21
- Node should report a supported LTS release
- Compose-compatible container orchestration should be available through `podman compose` or an equivalent command

## Repository Configuration Files

The repository contains `.env.example` as the baseline for local configuration.

Before infrastructure is started:

1. copy `.env.example` to `.env`
2. keep `.env` local only
3. do not commit secrets or machine-specific values
4. If a pre-existing `.env` file exists from previous work, remove or regenerate it from `.env.example` to avoid carrying stale or microservices-era values into the local runtime.

## Planned Local Runtime

Step 01 provides the local runtime in `infra/docker/compose.yml`.

The local environment uses:

- backend on port `38080`
- frontend on port `33100`
- glass frontend on port `33101`
- PostgreSQL on port `35432`
- MinIO API on port `39100`
- MinIO console on port `39101`
- MailHog SMTP on port `31025`
- MailHog UI on port `38025`

These are the current workspace defaults from `.env.example`. If those ports conflict with another local project, adjust `.env` before starting the stack.

## Start Local Infrastructure

From the repository root:

```powershell
Copy-Item .env.example .env
docker compose --env-file .env -f infra/docker/compose.yml up -d
```

If Docker Compose is not available, use your Compose-compatible alternative, for example:

```powershell
Copy-Item .env.example .env
podman compose --env-file .env -f infra/docker/compose.yml up -d
```

To stop the stack:

```powershell
docker compose --env-file .env -f infra/docker/compose.yml down
```

## Build Tool Conventions

When the backend is created, use the Maven Wrapper committed inside `apps/backend`.

Do not assume a globally installed Maven is required.

## Suggested Human Workflow

1. install the required tools
2. verify the versions
3. copy `.env.example` to `.env`
4. start local infrastructure with the documented compose command
5. use `docs/LOCAL_RUNBOOK.md` to start the backend and the baseline frontend, or optionally the glass frontend on port `33101`, and run the smoke validation
6. continue step by step in plan order

## What Is Not Required Yet

Before Step 2 starts, you do not need:

- Azure credentials
- Kubernetes tooling
- RabbitMQ
- a separate PostgreSQL installation outside Docker
