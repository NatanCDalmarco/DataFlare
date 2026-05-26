# DataFlare Local Runbook

This runbook reflects the command order that worked in this workspace on Windows PowerShell.

## Ports

- Frontend: `http://localhost:33100`
- Glass frontend: `http://localhost:33101`
- Backend: `http://localhost:38080`
- PostgreSQL: `localhost:35432`
- MinIO API: `http://localhost:39100`
- MinIO Console: `http://localhost:39101`
- MailHog UI: `http://localhost:38025`
- MailHog SMTP: `localhost:31025`

## 1. Start Infrastructure

Open a PowerShell terminal in the repository root and run:

```powershell
Set-Location "c:\Users\a200507700\OneDrive - Deutsche Telekom AG\Documentos\Faculdade\DataFlare"
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
podman compose --env-file .env -f infra/docker/compose.yml up -d
podman ps --format "table {{.Names}}`t{{.Status}}`t{{.Ports}}"
```

If you have Docker available instead of Podman, the equivalent command is:

```powershell
docker compose --env-file .env -f infra/docker/compose.yml up -d
```

## 2. Start Backend

Open a second PowerShell terminal and run:

```powershell
Set-Location "c:\Users\a200507700\OneDrive - Deutsche Telekom AG\Documentos\Faculdade\DataFlare\apps\backend"
\.\mvnw spring-boot:run "-Dspring-boot.run.profiles=local"
```

Wait until the log shows Tomcat started on port `38080`.

This is the PowerShell command order validated during the Step 18 hardening pass.

When the backend starts with the `local` profile, it provisions the full demo dataset automatically:

- admin: `admin@dataflare.local` / `DataflareAdmin123!`
- operator: `operator@dataflare.local` / `Operator123!`
- supervisor: `supervisor@dataflare.local` / `Supervisor123!`
- manager: `manager@dataflare.local` / `Manager123!`
- auditor: `auditor@dataflare.local` / `Auditor123!`

The local demo seed also creates catalog entries, one flaring event in each lifecycle status, workflow decision history, reporting rows, and audit samples for manual presentation.

## 3. Start Baseline Frontend

Open a third PowerShell terminal and run:

```powershell
Set-Location "c:\Users\a200507700\OneDrive - Deutsche Telekom AG\Documentos\Faculdade\DataFlare\apps\web"
npm install
npm run dev -- --host 0.0.0.0 --port 33100
```

If `node_modules` is already present and up to date, you can skip `npm install` on reruns.

## 4. Start Glass Frontend (Optional)

Open another PowerShell terminal and run:

```powershell
Set-Location "c:\Users\a200507700\OneDrive - Deutsche Telekom AG\Documentos\Faculdade\DataFlare\apps\web-glass"
npm install
npm run dev
```

The glass frontend is configured to bind to `http://localhost:33101` by default.

If you prefer a container instead of a dev server, run this from the repository root after infrastructure is up:

```powershell
podman compose --profile frontends --env-file .env -f infra/docker/compose.yml up -d web-glass
```

The Docker equivalent is:

```powershell
docker compose --profile frontends --env-file .env -f infra/docker/compose.yml up -d web-glass
```

## 5. Quick Health Check

Open a fourth PowerShell terminal and run:

```powershell
curl.exe --noproxy "*" http://localhost:38080/actuator/health
curl.exe --noproxy "*" -I http://localhost:38080/swagger-ui/index.html
curl.exe --noproxy "*" -I http://localhost:33100/
curl.exe --noproxy "*" -I http://localhost:33101/
curl.exe --noproxy "*" -I http://localhost:38025/
curl.exe --noproxy "*" -I http://localhost:39101/
```

The `--noproxy "*"` flag matters in environments with corporate proxy variables set.

## 6. Run End-to-End Smoke Test

From the repository root:

```powershell
Set-Location "c:\Users\a200507700\OneDrive - Deutsche Telekom AG\Documentos\Faculdade\DataFlare"
.\infra\scripts\local-smoke-test.ps1
```

This script verifies:

- admin login
- user creation for operator, supervisor, manager, and auditor roles
- catalog creation
- event create and update
- attachment upload
- event submission
- workflow review and approval
- audit queries for event, workflow, attachment, and actor filters

The smoke script still creates disposable role users with unique emails, so it remains valid even with the fixed local demo users already present.

## 7. Browser Endpoints

You can open these directly in a browser:

- Frontend app: `http://localhost:33100/`
- Glass frontend app: `http://localhost:33101/`
- Swagger UI: `http://localhost:38080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:38080/v3/api-docs`
- Backend health: `http://localhost:38080/actuator/health`
- MailHog UI: `http://localhost:38025/`
- MinIO Console: `http://localhost:39101/`

## 8. Stop Everything

To stop the frontends and backend, use `Ctrl+C` in their terminals.

To stop infrastructure from the repository root:

```powershell
Set-Location "c:\Users\a200507700\OneDrive - Deutsche Telekom AG\Documentos\Faculdade\DataFlare"
podman compose --env-file .env -f infra/docker/compose.yml down
```

If you started the optional glass frontend container profile, stop it with:

```powershell
Set-Location "c:\Users\a200507700\OneDrive - Deutsche Telekom AG\Documentos\Faculdade\DataFlare"
podman compose --profile frontends --env-file .env -f infra/docker/compose.yml down
```

If you used Docker instead of Podman:

```powershell
docker compose --env-file .env -f infra/docker/compose.yml down
```