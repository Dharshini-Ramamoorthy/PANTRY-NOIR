# PANTRY NOIR

> *"Good food deserves a second chance."*

A smart pantry management and zero-waste cooking platform built with **7 independently deployable Spring Boot microservices**, **Oracle 11g XE**, **MongoDB**, **TheMealDB**, and an **editorial React + Vite frontend**.

---

## Architecture & Port Map (`9xxx` Series)

| Service | Port | Database | Purpose |
| --- | --- | --- | --- |
| `discovery-server` | `9761` | — | Netflix Eureka Service Discovery |
| `api-gateway` | `9090` | — | Single entry point, CORS, JWT validation & header propagation |
| `auth-service` | `9081` | Oracle 11g XE (`pantry_auth`) | Registration, login, BCrypt, JWT generation, `/api/auth/me` |
| `pantry-service` | `9082` | Oracle 11g XE (`pantry_items`) | Inventory CRUD, normalization, expiry presets, urgency scoring, scheduler |
| `recipe-service` | `9083` | MongoDB (`pantry_noir_recipes`) | TheMealDB integration (`RestClient`), caching, weighted urgency ranking |
| `cooking-service` | `9084` | Oracle 11g XE (`pantry_cooking`) | Quantity-aware deductions, Saga orchestration, idempotency, history |
| `impact-service` | `9085` | Oracle 11g XE (`pantry_impact`) | Rescued/expired stats, rescue rate, achievements |
| `frontend` | `5180` | — | React + Vite editorial UI (proxies `/api` → `http://localhost:9090`) |

---

## 1. Oracle 11g XE Setup

Oracle 11g XE runs locally on `localhost:1521/XE`. Execute the schema isolation script as `SYSTEM`, then run each service's DDL under its own user:

```sql
-- As SYSTEM
@C:\PANTRY-NOIR\backend\oracle-init.sql

-- As each isolated user
sqlplus pantry_auth/pantry_auth@localhost:1521/XE @C:\PANTRY-NOIR\backend\auth-service\src\main\resources\schema-oracle.sql
sqlplus pantry_items/pantry_items@localhost:1521/XE @C:\PANTRY-NOIR\backend\pantry-service\src\main\resources\schema-oracle.sql
sqlplus pantry_cooking/pantry_cooking@localhost:1521/XE @C:\PANTRY-NOIR\backend\cooking-service\src\main\resources\schema-oracle.sql
sqlplus pantry_impact/pantry_impact@localhost:1521/XE @C:\PANTRY-NOIR\backend\impact-service\src\main\resources\schema-oracle.sql
```

All entities use Oracle 11g-compatible `@SequenceGenerator` (`allocationSize = 1`) — no Oracle 12c+ `IDENTITY` columns.

---

## 2. Running Locally

### Backend (STS or Maven CLI)
Import `C:\PANTRY-NOIR\backend` into Spring Tool Suite (STS) or run with Maven:

```powershell
cd C:\PANTRY-NOIR\backend
mvn clean test
```

Start order:
1. `discovery-server` (`9761`)
2. `auth-service` (`9081`), `pantry-service` (`9082`), `recipe-service` (`9083`), `cooking-service` (`9084`), `impact-service` (`9085`)
3. `api-gateway` (`9090`)

Check Eureka dashboard at `http://localhost:9761`.

### Frontend
```powershell
cd C:\PANTRY-NOIR\frontend
npm install
npm run dev
```

Open `http://localhost:5180`.

---

## 3. Running with Docker Compose

> Oracle 11g XE stays on the host machine and is reached via `host.docker.internal:1521`.

```powershell
# Build all services
docker compose build

# Start all services
docker compose up -d

# View logs
docker compose logs -f

# Rebuild a single service
docker compose up -d --build recipe-service

# Stop all services
docker compose down
```

---

## 4. Key Engineering Features

- **JWT Identity Isolation:** API Gateway strips any client-supplied `X-User-Id` / `X-User-Email` / `X-User-Role` headers and injects verified claims downstream.
- **Ingredient Normalization & Smart Matching:** Strips freshness descriptors (`" Fresh Spinach "` → `"spinach"`) and singularizes safely without substring false positives.
- **Weighted Urgency Scoring:** `CRITICAL` (0–1 days) = **10 pts**, `WARNING` (2–3 days) = **5 pts**, `FRESH` (4+ days) = **1 pt**.
- **Saga Cooking Confirmation:** Explicit states (`PENDING` → `PANTRY_UPDATED` → `COMPLETED` / `COMPENSATED` / `FAILED`) with idempotency keys and compensating rollback if downstream recording fails.
- **Daily Expiry Cleanup Scheduler:** Marks items with `expiryDate < today` as `EXPIRED` without deleting records; items expiring today remain `ACTIVE` (`CRITICAL`).
