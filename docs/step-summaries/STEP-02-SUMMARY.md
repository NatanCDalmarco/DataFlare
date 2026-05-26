# Step 02 Summary

## What Was Implemented

- Docker Compose configuration with all 4 core local infrastructure services: PostgreSQL, RabbitMQ, MinIO, and MailHog.
- PostgreSQL initialization SQL script that creates all 7 logical service databases on first container startup.
- Automated MinIO bucket creation via a one-shot `minio-init` container (no manual setup required).
- `.env.example` at the repository root documenting all environment variables with safe local defaults.
- Observability stack (Prometheus, Grafana, Loki, Tempo) wired as an opt-in Docker Compose profile (`--profile observability`).
- Prometheus and Tempo placeholder configs in `infra/observability/`.
- Infra README with quick-start instructions, port reference table, web UI URLs, and service connection string examples.

## Main Decisions

- **Single compose file with profiles**: the observability stack is included in the same `docker-compose.yml` behind `--profile observability` rather than a separate file. This avoids file composition complexity while keeping the core startup fast and lean.
- **Named volumes**: all stateful services use named Docker volumes (`dataflare_postgres_data`, etc.) so data survives `docker compose down` and is only removed with `down -v`.
- **Startup health ordering**: PostgreSQL uses `pg_isready` health check; RabbitMQ uses `rabbitmq-diagnostics ping`; MinIO uses an HTTP liveness endpoint. The `minio-init` container only runs after MinIO is healthy.
- **MinIO init is a one-shot container** (`restart: "no"`). The `--ignore-existing` flag on `mc mb` makes it idempotent on subsequent starts.
- **MailHog v1.0.1** used as the local SMTP sink — emails are captured and viewable at http://localhost:8025 with no real delivery.
- **Observability configs are placeholders**: `prometheus.yml` has all service scrape targets commented out; they will be uncommented in Step 24. `tempo.yml` is a minimal single-binary config.
- **Pinned image tags**: all images use specific version tags (not `:latest`) except where the image publisher uses date-based releases (MinIO), to ensure reproducible environments.

## Main Files Created or Changed

- `.env.example` — all environment variables with documented defaults
- `infra/docker/docker-compose.yml` — full local runtime (core + observability profile)
- `infra/docker/README.md` — usage guide, port table, web UI URLs, connection string examples
- `infra/scripts/init-db.sql` — creates all 7 PostgreSQL databases on first startup
- `infra/observability/prometheus.yml` — placeholder Prometheus config (scrape targets commented out)
- `infra/observability/tempo.yml` — minimal Tempo tracing config
- `IMPLEMENTATION_PLAN.md` — Step 02 status updated to Completed

## Main Classes, Functions, Endpoints, or Components

None. This step is infrastructure-only — no application source code was introduced.

## Notes for the Next Step

- Steps 03–10 can now start their services and connect to this runtime.
- Each Spring Boot service should use `application-local.yml` (or equivalent) with the following connection values:
  - PostgreSQL: `localhost:5432`, user `dataflare`, password `dataflare123`
  - RabbitMQ: `localhost:5672`, user `dataflare`, password `dataflare123`
  - MinIO: `http://localhost:9000`, access key `dataflare`, secret `dataflare123`
  - MailHog: SMTP at `localhost:1025`
- Step 03 starts the api-gateway; it does not need a database connection.
- The `infra/observability/` directory has placeholder configs. Do not wire services to these until Step 24.
- If port conflicts arise on the host machine, all ports can be overridden via `.env` (e.g., `POSTGRES_PORT=5434`).
