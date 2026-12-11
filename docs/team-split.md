# HackOrbit — 3-Member Team Split, Parallel Execution & Merge Playbook

**Team:** NeuralNexus (**Team ID:** `089`)  
**Members:**
- **P. Chaithanya Raj (Team Lead)** — **Role 1: Core Backend, Database & Platform (`backend/` Core)**
- **Shaik Sameer Ahmed / Shaik Rahimullah** *(assign 1 member)* — **Role 2: Frontend & 3D Globe (`frontend/`)**
- **Shaik Sameer Ahmed / Shaik Rahimullah** *(assign 1 member)* — **Role 3: External APIs, Discovery & AI Integration (`backend/` Adapters/AI + `infra/`)**

> **Golden Rule:** All 3 tracks must strictly follow [`api.md`](./api.md), [`design.md`](./design.md), and [`knowledgebased.md`](./knowledgebased.md). Never change an endpoint path, response envelope, or DB column name without announcing it and updating the doc first.

---

## 1. Clear Ownership & Package Boundaries (Zero-Conflict Split)

Keeping folder and Java package boundaries strict guarantees all three developers can push code simultaneously without stepping on each other's files.

### Role 1: Core Backend, Database & Platform (Team Lead — P. Chaithanya Raj)
**Primary Workspace:** `backend/src/main/java/com/hackorbit/...` + `backend/src/main/resources/db/migration/`

**Owned Backend Packages:**
- `common` — API success/error envelopes, global exception handler, CORS, validation, UTC helpers, security config
- `auth` & `users` — Spring Security, JWT (`register`, `login`, `refresh`, `me`), `USER`/`ADMIN` RBAC, preferences, saved hackathons
- `hackathons`, `organizations`, `people`, `problems` — Canonical entities, Flyway SQL migrations (all 23 tables), DTOs, public list/filter/detail endpoints, `GET /api/v1/explore/globe`, `GET /api/v1/explore/filters`
- `workspaces`, `notifications`, `admin` — Workspace CRUD, task status lifecycle (`TODO`..`SKIPPED`), progress stats, notifications, admin dashboard & duplicate review queue endpoints
- `GET /api/v1/health` and database/backend deployment

**What Role 1 Exposes to Role 3 (Service Interfaces):**
- `HackathonPersistencePort` / `HackathonService` (upsert normalized events, write `event_change_history`, enqueue uncertain matches to review queue)
- `ResearchPersistencePort` (store `research_reports`, `research_sources`, `research_claims`, `claim_sources`, `research_papers`)
- `RoadmapPersistencePort` (store `roadmaps`, `roadmap_stages`, `roadmap_tasks` and retrieve workspace/stage context for the mentor)

---

### Role 2: Frontend & 3D Globe
**Primary Workspace:** `frontend/`

**Owned Modules & Routes:**
- **Foundation:** React + TypeScript + Vite, Tailwind CSS, Router, TanStack Query (focus refetch + 60s dashboard/globe polling), `shared/api` client matching `api.md` envelopes & JWT refresh
- **Directory & Event Pages (`discovery`, `hackathons`, `problems`):**
  - `/` (Dashboard: upcoming & recently updated)
  - `/discover` (Search, multi-facet filters, pagination, sorting)
  - `/hackathons/:id` (Official details, provenance URLs, `event_change_history`, saved toggle)
  - `/organizations/:id`, `/people/:id`, `/calendar`, `/saved`, `/notifications`
- **Interactive 3D Globe (`globe`):**
  - `/explore` using `three` + `@react-three/fiber` + orbit controls + licensed local Earth texture (with attribution)
  - Plot **only** `physicalEvents` (`coordinatesVerified = true`), cluster at world zoom, click marker → preview card → `/hackathons/{id}`
  - Separate UI collections/drawers for `onlineEvents` and `unlocatedEvents` (never fake map pins)
  - Synchronized filters (`/explore/filters`), keyboard selection, reduced-motion support, and **accessible list fallback** on WebGL failure
- **Intelligence, Roadmap, Workspace & Admin UI (`intelligence`, `roadmaps`, `workspaces`, `admin`):**
  - Trigger & poll async research (`POST /hackathons/{id}/research`, `GET /research/jobs/{jobId}`), visually separating `OFFICIAL_FACT`, `RESEARCHED_FACT`, and `AI_RECOMMENDATION` with `accessedAt` & source links
  - `/problems/:id` (verbatim official wording + analysis + related papers)
  - `/roadmaps/:id` (all 26 stages `A–Z`, `NOT_APPLICABLE` badges, dependencies, endpoint refs)
  - `/workspaces/:id` (task board, progress bar, contextual AI mentor chat)
  - `/admin` (source health, job monitor, uncertain duplicate review queue)

---

### Role 3: External APIs, Discovery Adapters & AI Integration
**Primary Workspace:** `backend/src/main/java/com/hackorbit/{sources,discovery,scheduler,ai,research,papers,roadmaps}/` + `infra/`

**Owned Responsibilities:**
- **Discovery & External APIs (`sources`, `discovery`, `scheduler`):**
  - `HackathonSourceAdapter` interface (`sourceKey()`, `discover()`, `fetchDetails()`) + source registry & enable/disable toggles
  - Integrate **≥ 3 permitted source types** (`PUBLIC_API`, `RSS_FEED`, `PUBLIC_PAGE` / `MANUAL_IMPORT`) with fixture data, timeouts, per-source rate limits, and SSRF-safe HTTP client (blocking private/loopback IPs and unsafe redirects)
  - Normalization (UTC timestamps, verified coordinate rules, canonical URLs), deduplication (external ID + canonical URL first; candidate title+organizer+dates → review queue), and field-level diffing (`event_change_history`)
  - Idempotent `discovery_jobs` + bounded exponential backoff + internal scheduler endpoints (`/api/v1/internal/scheduler/{discovery,refresh,expiry}`) protected by `X-HackOrbit-Scheduler-Token`
  - `infra/` Cloudflare Workers Cron configuration (`0 */3 * * *`, `0 */6 * * *`, `0 */12 * * *`, `0 2 * * *`)
- **AI & Search Integration (`ai`, `research`, `papers`, `roadmaps`):**
  - Provider-neutral `AIProviderAdapter` & `SearchProviderAdapter` (always build `mock` adapters first for offline/test safety, then live Gemini/Search adapters)
  - Orchestrate the **9 AI agents** (`EVENT_RESEARCH`, `ORGANIZATION_INTELLIGENCE`, `PEOPLE_INTELLIGENCE`, `SPONSOR_COLLABORATOR`, `PROBLEM_ANALYSIS`, `PAPER_RESEARCH`, `ROADMAP_ARCHITECT`, `PROJECT_MENTOR`, `VERIFICATION`)
  - Enforce prompt-injection safety (external pages = untrusted data), claim-to-source verification (`VERIFIED_OFFICIAL`, `VERIFIED_SECONDARY`, `UNVERIFIED`, `CONFLICTED`, `NOT_PUBLIC`), and graceful `PARTIAL` saves on quota exhaustion (`429`/`503`)
  - Enforce the **26-stage A–Z roadmap schema validator** (all `A–Z` present, acyclic dependencies, time budget check, valid `api.md` endpoint refs) and contextual `PROJECT_MENTOR` chat logic

---

## 2. Parallel Phase-by-Phase Execution Plan

Work runs in **4 parallel waves** instead of waiting sequentially:

| Wave & Phases | Role 1: Backend Lead | Role 2: Frontend | Role 3: API & AI Integration |
|---|---|---|---|
| **Wave 1: Foundation**<br>*(Phases 1–2 + early 5/3)* | Init Spring Boot/Maven, Flyway schema (23 tables), JWT auth, response envelopes, `/health`, `/hackathons*`, `/explore/globe`, `/users/me*`, seed fixture data (`DEMO-IN-001..004`) | Init Vite + React + TS + Tailwind + Router + TanStack Query; build layout shell, auth pages, and API client using mock JSON matching `api.md` | Build `HackathonSourceAdapter` interface, SSRF-safe HTTP client, `mock` AI/Search adapters, and research/roadmap JSON schema definitions + fixtures |
| **Wave 2: Discovery & Globe**<br>*(Phases 3–6)* | Expose `HackathonPersistencePort`, implement `/sources*`, `/admin/discovery/*`, `/admin/review-queue/*`, and hook up internal scheduler auth | Build `/`, `/discover`, `/hackathons/:id`, `/saved`, `/calendar`; build `/explore` **3D Globe** + clusters + filters + WebGL list fallback | Implement 3 permitted source adapters, normalization, dedup engine, field-diff history, idempotent `discovery_jobs`, and `infra/` UTC cron scripts |
| **Wave 3: AI & Execution**<br>*(Phases 7–9)* | Wire async `202` research/analysis/roadmap job endpoints, implement `/workspaces*` & `/workspaces/{id}/tasks*` ownership & progress | Build intelligence report UI (fact class separation), `/problems/:id`, `/roadmaps/:id` (all 26 A–Z stages), and `/workspaces/:id` + mentor chat UI | Implement 9-agent orchestrator, `VERIFICATION` & `PAPER_RESEARCH`, A–Z `ROADMAP_ARCHITECT` + validator, and contextual `PROJECT_MENTOR` service |
| **Wave 4: Ops, QA & Launch**<br>*(Phases 10–11)* | Implement `/notifications*`, admin audit logs, contract/security tests, provision PostgreSQL & deploy backend | Build `/admin` views & notification bell; test mobile/desktop, WebGL fallback, loading/empty/error states; deploy frontend | Test source/AI quota outages & prompt-injection fixtures; configure live Cloudflare Cron secrets; prepare cached demo fallback |

---

## 3. Git Branching & Exact Merge Checkpoints

### Branch Structure
- `main` — Always demoable, protected; only receives tested merges from `dev`.
- `dev` — Shared integration branch where all 3 tracks converge at each milestone.
- Feature branches per role:
  - Backend: `feat/backend-core`, `feat/backend-workspaces`
  - Frontend: `feat/frontend-directory`, `feat/frontend-globe`, `feat/frontend-ai-ui`
  - API & AI: `feat/adapters-discovery`, `feat/ai-orchestrator`, `feat/roadmap-mentor`

### The 5 Merge Checkpoints (When & How to Merge)

#### Merge Point M1 — Contract & Backend Foundation Lock *(End of Wave 1)*
- **Who merges:** Role 1 (`feat/backend-core` → `dev`).
- **What lands:** Working Spring Boot app, Flyway migrations, JWT auth, `/api/v1/health`, `/hackathons*`, `/explore/globe`, and seeded demo fixtures (`DEMO-IN-001`, `DEMO-GL-002`, `DEMO-ON-003`, `DEMO-COL-004`).
- **Gate before merge:** `mvn test` passes; `GET /api/v1/health` returns `200`; `GET /api/v1/explore/globe` returns valid JSON envelope.
- **Why this point:** Immediately unblocks Role 2 (switches frontend from static mocks to live local backend) and gives Role 3 concrete Java interfaces and DB tables to target.

#### Merge Point M2 — Directory + 3-Source Discovery Sync *(Mid Wave 2)*
- **Who merges:** Role 3 (`feat/adapters-discovery` → `dev`), then Role 2 (`feat/frontend-directory` → `dev`).
- **What lands:** 3 permitted source adapters, deduplication, `event_sources` provenance, and React Dashboard + `/discover` + `/hackathons/:id`.
- **Gate before merge:**
  1. Trigger discovery twice on fixtures → **0 duplicate events** created.
  2. Disable/break 1 source adapter → the other 2 still succeed (`PARTIAL` status).
  3. Frontend `/discover` renders DB-backed events with official links and UTC→local timestamps.

#### Merge Point M3 — 3D Globe & Automated Refresh *(End of Wave 2)*
- **Who merges:** Role 2 (`feat/frontend-globe` → `dev`) and Role 3 (`feat/scheduler-refresh` → `dev`).
- **What lands:** `/explore` 3D Globe + clusters + list fallback, plus UTC cron endpoints + `event_change_history` diffing.
- **Gate before merge:**
  1. Verified coordinates (`DEMO-IN-001`) plot accurately; `DEMO-ON-003` appears **only** in the Online drawer.
  2. Modify a fixture deadline and call `/internal/scheduler/refresh` → `event_change_history` records old/new values and UI reflects update.
  3. Disabling WebGL renders the accessible list fallback cleanly.

#### Merge Point M4 — AI Intelligence & A–Z Roadmap *(End of Wave 3)*
- **Who merges:** Role 3 (`feat/ai-orchestrator` → `dev`), Role 1 (`feat/backend-workspaces` → `dev`), then Role 2 (`feat/frontend-ai-ui` → `dev`).
- **What lands:** All 9 AI agents, claim/source persistence, problem analysis, paper discovery, 26-stage A–Z roadmap + validator, and workspace/mentor endpoints + UI.
- **Gate before merge:**
  1. `POST /hackathons/{id}/research` returns `202` and produces claims linked to `research_sources` (with `OFFICIAL_FACT` separate from `AI_RECOMMENDATION`).
  2. `POST /problems/{id}/roadmaps` returns all 26 stages `A–Z` with valid `/api/v1` endpoint refs and no dependency cycles.
  3. Simulated AI quota error marks job `PARTIAL`/`FAILED` without losing saved facts.

#### Merge Point M5 — Full System Integration, Testing Gate & Release *(End of Wave 4)*
- **Who merges:** All final polish branches (`notifications`, `/admin`, deployment configs) → `dev` → `main`.
- **Gate before merging `dev` → `main` (from `testing.md`):**
  - Run the **12-step End-to-End Acceptance Scenario**:
    1. Run 3-source discovery → verify provenance → re-run & verify 0 duplicates.
    2. Update fixture deadline → run refresh → confirm change history.
    3. Filter 3D Globe (India / Online) → select marker → open detail.
    4. Trigger event research → inspect official vs. researched facts.
    5. Run problem analysis → generate 26-stage A–Z roadmap.
    6. Create workspace → update task status → ask AI mentor → verify valid endpoint ref in reply.
  - Security checks pass (no keys in `frontend/dist`, `USER` blocked from `/admin/*`, wrong scheduler token rejected, SSRF blocked).
  - Tag `v1.0-demo` on `main`, deploy PostgreSQL + Backend + Frontend + Cron, and record the 5–7 minute backup video per [`demo.md`](./demo.md).

---

## 4. Practical Merge & Conflict-Avoidance Workflow

Follow this exact sequence at each checkpoint (`M1`–`M5`) so merges stay smooth:

1. **Pull latest `dev` before opening a PR:**
   ```bash
   git checkout dev
   git pull origin dev
   git checkout <your-feature-branch>
   git merge dev
   ```
2. **Resolve any conflicts locally** on your feature branch and run tests (`mvn test` for backend, `npm run build` / `npm test` for frontend).
3. **Never touch another role's files without coordinating:**
   - Need a new API field? Update `docs/api.md` first and notify all 3 members.
   - Need a new DB table/column? Role 1 creates the next sequential Flyway migration (`V<N>__*.sql`) to avoid version number collisions!
4. **Merge order inside `backend/`:** Always merge **Flyway/Entities (Role 1)** → **Adapters/AI (Role 3)** → **Frontend (Role 2)** so schema and API contracts are live before UI integration tests run.
5. **Pre-demo Freeze:** Freeze feature merges into `main` at least **3 hours before judging**; spend the final window running `demo.md` scenes end-to-end with cached fallback fixtures ready.
