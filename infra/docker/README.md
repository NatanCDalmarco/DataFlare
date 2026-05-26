# Local Runtime

This directory contains the Step 01 local infrastructure scaffold for DataFlare.

## Services

- PostgreSQL 16 for the single `dataflare` database
- MinIO for local attachment storage
- MailHog for local email capture

## Files

- `compose.yml` starts the local runtime stack
- `postgres/initdb/00-create-dataflare.sql` provides a fallback database creation step on first initialization

## Usage

From the repository root:

```powershell
Copy-Item .env.example .env
docker compose --env-file .env -f infra/docker/compose.yml up -d
```

If you use Podman instead of Docker:

```powershell
Copy-Item .env.example .env
podman compose --env-file .env -f infra/docker/compose.yml up -d
```

## Endpoints

- PostgreSQL: `localhost:35432`
- MinIO API: `http://localhost:39100`
- MinIO console: `http://localhost:39101`
- MailHog SMTP: `localhost:31025`
- MailHog UI: `http://localhost:38025`

These values come from the checked-in `.env.example`. Override them in `.env` if your machine already uses one of these ports.

## Notes

- The compose stack intentionally contains only PostgreSQL, MinIO, and MailHog.
- Backend and frontend application containers are out of scope for Step 01.
- The MinIO init container creates the `dataflare-attachments` bucket if it does not already exist.
- The explicit `--env-file .env` flag keeps port substitution reliable across different Compose providers.