# Multi-Organization Container & Kubernetes Pod Deployment

This folder contains ready-to-run deployment configurations to isolate each organization's voting service into its own **Docker container** or **Kubernetes pod + namespace**.

## How Per-Organization Isolation Works

The Spring Boot application reads tenant isolation environment variables via `TenantConfig` (`src/main/java/com/votesystem/config/TenantConfig.java`):

| Environment Variable | Default | Purpose |
| --- | --- | --- |
| `APP_ORG_NAME` | `ALL` | Locks the container/pod to a single organization (e.g., `"CRCE College"`, `"Infosys"`). |
| `APP_ORG_TYPE` | `GENERAL` | Organization category (`SCHOOL_COLLEGE`, `CORPORATE`, `COMMUNITY_NGO`, `CIVIC_GOVERNMENT`, `GENERAL`). |
| `APP_ELECTION_TITLE` | Auto-generated | Initial election title seeded when the pod's database is empty. |
| `APP_ORG_ADMIN_USERNAME` | *(empty)* | Optional dedicated `ORG_ADMIN` username seeded on first boot. |
| `APP_ORG_ADMIN_PASSWORD` | *(empty)* | Optional dedicated `ORG_ADMIN` password seeded on first boot. |

Health and readiness checks are served at `GET /health` (`PublicAuditController.health()`).

---

## Option A: Run Each Organization in a Separate Docker Container

1. Copy the sample environment file and set passwords/API keys:
   ```powershell
   Copy-Item deploy/docker/.env.example deploy/docker/.env
   ```
2. Add local host entries (optional, for subdomain routing via Nginx):
   ```text
   127.0.0.1 crce.voting.local infosys.voting.local
   ```
3. Build and start isolated containers (`voting-crce` + `db-crce`, `voting-infosys` + `db-infosys`, and `gateway`):
   ```powershell
   docker compose -f deploy/docker/docker-compose.multi-org.yml --env-file deploy/docker/.env up -d --build
   ```
4. Access each isolated organization container:
   - `http://crce.voting.local`
   - `http://infosys.voting.local`

---

## Option B: Run Each Organization in a Separate Kubernetes Pod & Namespace

### Using Helm (Recommended for Adding Many Organizations)
Build and push the image (`docker build -t your-registry/face-verified-voting-system:1.0.0 .`), then deploy any organization with one command:

```powershell
.\deploy\k8s\deploy-org.ps1 `
  -OrgSlug "crce" `
  -OrgName "CRCE College" `
  -OrgType "SCHOOL_COLLEGE" `
  -DbUrl "jdbc:mysql://YOUR_TIDB_HOST:4000/votesystem_crce?useSSL=true" `
  -DbUser "voting_crce" `
  -DbPassword "STRONG_PASS" `
  -AdminPassword "CRCE_ADMIN_PASS" `
  -IngressHost "crce.voting.example.com"
```

### Using Plain `kubectl` (No Helm)
Edit secrets/DB URLs in `deploy/k8s/examples/crce-infosys-pods.yaml`, then apply:
```powershell
kubectl apply -f deploy/k8s/examples/crce-infosys-pods.yaml
```
