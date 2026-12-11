<div align="center">

<img src="docs/assets/hero-banner.svg" alt="HackOrbit — Global Opportunity Intelligence & Execution Platform" width="100%" />

<br/><br/>

[![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](backend/pom.xml)
[![Spring Boot 4.0.6](https://img.shields.io/badge/Spring%20Boot-4.0.6-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](backend/pom.xml)
[![Supabase PostgreSQL 17](https://img.shields.io/badge/Supabase-PostgreSQL%2017-3ECF8E?style=for-the-badge&logo=supabase&logoColor=white)](backend/src/main/resources/db/migration)
[![Flyway V1-V6](https://img.shields.io/badge/Flyway-V1%E2%80%93V6%20Live-CC0200?style=for-the-badge&logo=flyway&logoColor=white)](backend/src/main/resources/db/migration)
[![Tests 16 Passing](https://img.shields.io/badge/Integration%20Tests-16%2F16%20Passing-10B981?style=for-the-badge&logo=checkmarx&logoColor=white)](backend/src/test/java/com/hackorbit)
[![Team 089](https://img.shields.io/badge/Team%20089-NeuralNexus-818CF8?style=for-the-badge)](#team-neuralnexus--team-id-089)

<p>
  <strong>Global Hackathon, Conference &amp; Competition Intelligence Backend · Provenance-Backed APIs · 26-Stage A–Z Roadmap Engine</strong>
</p>

[Architecture](#system-architecture) • [Backend Showcase](#backend-engine--schema-showcase) • [API Modules](#backend-progress--api-modules) • [Adapters Registry](#planned-adapter-registry-track-a) • [Quickstart](#local-quickstart) • [Team](#team-neuralnexus--team-id-089)

</div>

---

## What Is HackOrbit?

Most portals act as static event lists. **HackOrbit** is an end-to-end **Discovery + Intelligence + Execution** platform across **Hackathons**, **Developer Conferences**, and **Algorithmic/ML Competitions**:

| Pillar | What the Backend Delivers | Core Engineering Guarantee |
|---|---|---|
| **1. Discover** | Multi-type opportunity registry (`HACKATHON`, `CONFERENCE`, `COMPETITION`) with source provenance & change history | Zero fabricated URLs, prizes, or deadlines; provenance stored in `event_sources` |
| **2. Explore** | Segregated globe payload (`GET /api/v1/explore/globe` → `physicalEvents`, `onlineEvents`, `unlocatedEvents`), facet filters, user-skill match scoring, `.ics` calendar export | Online events never receive fake map coordinates; all timestamps stored in UTC |
| **3. Understand** | Async research jobs (`202 Accepted`), evidence-linked claims (`OFFICIAL_FACT` vs `RESEARCHED_FACT` vs `AI_RECOMMENDATION`), verbatim problem analysis, paper retrieval | Missing facts explicitly return `NOT_PUBLIC`; external evidence preserves `accessedAt` |
| **4. Build** | **26-stage A–Z Roadmaps** + **AI Project Lab** sessions/tasks/chat, plus Registrations, Documents, Certificates (`HO-2026-*` verification), Community, Notifications+ & Admin Console | Acyclic `A–Z` schema validation; strict JWT + `USER`/`ADMIN` RBAC |

---

## System Architecture

<div align="center">
  <img src="docs/assets/architecture-flow.svg" alt="HackOrbit Modular Monolith Architecture Flow" width="100%" />
</div>

<details>
<summary><strong>View Interactive Mermaid Data-Flow &amp; Database ER Diagram</strong></summary>

```mermaid
flowchart LR
    subgraph Ingestion["External Sources & Academic APIs (Track A)"]
        S1["Public Feeds<br/>Devpost · Codeforces · Developers.events"]
        S2["Conference & Contest APIs<br/>Confs.tech · WikiCFP · CLIST · Kaggle"]
        S3["Academic Retrieval<br/>OpenAlex · arXiv · Crossref"]
    end

    subgraph Core["Spring Boot 4 Modular Monolith (/api/v1)"]
        AUTH["Auth & JWT RBAC<br/>USER / ADMIN"]
        OPP["Opportunities · Globe<br/>Matches · Calendar"]
        ACT["Registrations · Docs<br/>Certificates · Community"]
        LAB["Research · Papers<br/>A–Z Roadmaps · AI Lab"]
        OPS["Notifications+<br/>Admin Console · Audit"]
    end

    subgraph DB["Persistence & Providers"]
        PG[("Supabase PostgreSQL 17<br/>Flyway V1–V6")]
        AI["AiProviderPort<br/>Gemini / OpenAI-Compat / Mock"]
    end

    Ingestion -->|SSRF Guard + Dedup| Core
    Core <--> PG
    LAB <--> AI
```

```mermaid
erDiagram
    USERS ||--o{ USER_SKILLS : has
    SKILLS ||--o{ USER_SKILLS : maps
    USERS ||--o{ SAVED_OPPORTUNITIES : bookmarks
    OPPORTUNITIES ||--o{ SAVED_OPPORTUNITIES : saved_in
    OPPORTUNITIES ||--o{ PROBLEM_STATEMENTS : contains
    OPPORTUNITIES ||--o{ OPPORTUNITY_REGISTRATIONS : accepts
    OPPORTUNITIES ||--o{ CERTIFICATES : issues
    OPPORTUNITIES ||--o{ COMMUNITY_POSTS : discusses
    PROBLEM_STATEMENTS ||--o{ ROADMAPS : generates
    ROADMAPS ||--o{ PROJECT_LAB_SESSIONS : runs_in
    USERS ||--o{ NOTIFICATIONS : receives
    USERS ||--o{ ADMIN_AUDIT_LOGS : records
```

</details>

---

## Backend Engine & Schema Showcase

<div align="center">
  <img src="docs/assets/backend-showcase.svg" alt="HackOrbit Spring Boot Backend API and Flyway V1-V6 Showcase" width="100%" />
</div>

<details>
<summary><strong>View Live Supabase Verification Snapshot (Verified via Spring Boot + PowerShell)</strong></summary>

- `GET /api/v1/health` → `status: UP`, `database: UP`, `service: HackOrbit`
- `GET /api/v1/explore/globe` → separates `physicalEvents`, `onlineEvents`, and `unlocatedEvents` across `HACKATHON`, `CONFERENCE`, and `COMPETITION`
- `POST /api/v1/certificates` & `GET /api/v1/certificates/verify/{code}` → generates & publicly verifies `HO-2026-*` credentials
- `POST /api/v1/problems/{id}/analyze` → queues async `PROBLEM_ANALYSIS` research job (`status: QUEUED`)
- `GET /api/v1/notifications/preferences` → configurable email/in-app/deadline/match/application toggles
- `GET /api/v1/admin/dashboard` → role-protected RBAC console returning live Supabase counts & audit logs

</details>

---

## 26-Stage A–Z Execution Pipeline

<div align="center">
  <img src="docs/assets/az-orbit-pipeline.svg" alt="26-Stage A-Z Roadmap Pipeline" width="100%" />
</div>

Every generated roadmap validates **all 26 stages (`A` through `Z`)** via `RoadmapValidator`—enforcing acyclic dependencies, time budgets, `/api/v1` endpoint references, and explicit `NOT_APPLICABLE` rationales rather than silently skipping stages.

---

## Backend Progress & API Modules

The **Spring Boot 4.0.6 (Java 21)** modular monolith backend is **implemented through Phase 9**, verified against both **H2 (`MODE=PostgreSQL`)** and live **Supabase PostgreSQL 17**, with **`16/16` integration tests passing**.

| Phase | Domain Modules & Flyway Migrations | Status |
|---|---|---|
| **Phase 0–1** | `V1` schema, Health (`/api/v1/health`), JWT Auth (`/auth/register`, `/login`, `/refresh`, `/me`), RBAC (`USER`/`ADMIN`), Envelope & Exception Handling | **Done & Live** |
| **Phase 2** | `V2`–`V3` schema, Opportunities (`HACKATHON`, `CONFERENCE`, `COMPETITION`), Globe (`/explore/globe`), Facets, Calendar `.ics` export, Profiles/Skills, User-Match scoring, Orgs/People/Problems, Demo fixtures | **Done & Live** |
| **Phase 5** | `V4` schema, Registrations (`PENDING`..`WITHDRAWN`), Document uploads/refs, My Activity, Certificate generation/download/public verify (`/certificates/verify/{code}`), Community Posts/Comments/Reactions | **Done & Live** |
| **Phase 8** | `V5` schema, Async Research (`202` jobs), Verbatim Problem Analysis, Related Papers, 26-Stage A–Z Roadmap + Validator, **AI Project Lab** projects/sessions/chat (`AiProviderPort`) | **Done & Live** |
| **Phase 9** | `V6` schema, **Notifications+** (unread count, mark-read, read-all, preferences, auto alerts), **Admin Console** (users, opportunities CRUD, registration review, sources, discovery/research jobs, duplicate review queue, audit logs) | **Done & Live** |
| **Phase 3–4** | Live `HackathonSourceAdapter` implementations, SSRF-safe HTTP fetcher, normalization/diffing engine, internal cron scheduler (`/internal/scheduler/*`) | **Next (Track A)** |
| **Phase 7 (Live)** | Live `GeminiAiProviderAdapter` + `OpenAlex` / `arXiv` / `Crossref` / Search adapters | **Next (Track A)** |
| **Phase 6** | React + TypeScript + Vite + Tailwind + Three.js 3D Globe client in `frontend/` | **Next (Track B)** |
| **Phase 10–11** | Full outage/quota/WebGL fallback QA + Render/Vercel/Cloudflare deployment | **Final Gate** |

*(Scoped out per team spec: OTP email verification & multi-user real-time team workspaces.)*

---

## Planned Adapter Registry (Track A)

HackOrbit isolates every external dependency behind swappable Java interfaces so a single upstream rate limit never breaks the platform:

<details>
<summary><strong>View All Source, AI &amp; Academic Adapters</strong></summary>

1. **Opportunity Discovery (`HackathonSourceAdapter`)**
   - *Hackathons:* `DevpostApiAdapter` (`devpost.com/api/hackathons`), `GtmHackathonsAdapter` (`feed.xml` & `/api/events`), `PublicPageJsonLdAdapter` (`Schema.org/Event` with `robots.txt` + SSRF guard), `ManualImportAdapter`.
   - *Conferences:* `DevelopersEventsAdapter` (`developers.events/all-events.json` & `/all-cfps.json`), `ConfsTechGitHubAdapter` (`tech-conferences/conference-data`), `WikiCfpRssAdapter`.
   - *Competitions:* `CodeforcesApiAdapter` (`codeforces.com/api/contest.list`), `ClistAggregatorAdapter` (`clist.by/api/v4/contest/` — free key), `KaggleCompetitionsAdapter` (`kaggle.json` — free token).
2. **AI / LLM Providers (`AiProviderPort`)**
   - `MockAiProviderAdapter` *(active default for tests/offline fallback)*, `GeminiAiProviderAdapter` (`AI_PROVIDER=gemini`), `OpenAiCompatibleAiAdapter` *(fallback for Groq/OpenRouter/OpenAI/Ollama)*.
3. **Academic & Web Retrieval (`SearchProviderAdapter`)**
   - `OpenAlexSearchAdapter` (`api.openalex.org/works`), `ArxivSearchAdapter` (`export.arxiv.org/api/query`), `CrossrefSearchAdapter` (`api.crossref.org/works`), optional `TavilySearchAdapter` / `SerperSearchAdapter`.

</details>

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Backend** | Java 21, Spring Boot `4.0.6`, Spring Security (`USER`/`ADMIN`), JJWT `0.12.6`, Spring Data JPA, Flyway |
| **Database** | PostgreSQL 17 (Supabase) in `local`/`prod`; H2 (`MODE=PostgreSQL`) in `test` |
| **Frontend *(Planned)*** | React, TypeScript, Vite, Tailwind CSS, TanStack Query, Three.js + React Three Fiber |
| **Scheduler / Infra** | Spring `@Scheduled` + Cloudflare Workers Cron (UTC) · Docker Compose (`infra/`) |
| **AI & Retrieval** | Provider-neutral `AiProviderPort` (`mock` / `gemini` / `openai-compatible`), OpenAlex & arXiv |

---

## Local Quickstart

### Prerequisites
- **Java 21+** (Maven Wrapper `.\mvnw.cmd` / `./mvnw` is bundled in `backend/`)
- **PostgreSQL 17** or **Supabase PostgreSQL** connection string
- *(Optional)* **Docker** via [`infra/docker-compose.yml`](infra/docker-compose.yml)

### 1. Configure Environment
Copy [`.env.example`](.env.example) and set your database + JWT values:

```powershell
# PowerShell session example (never commit real secrets)
$env:DATABASE_URL="jdbc:postgresql://<host>:5432/postgres?sslmode=require"
$env:DATABASE_USERNAME="<db-user>"
$env:DATABASE_PASSWORD="<db-password>"
$env:JWT_SECRET="replace-with-a-32-plus-byte-random-secret-key"
```

### 2. Run Backend & Integration Tests

```powershell
cd backend
.\mvnw.cmd -B test          # Runs all 16 integration tests on H2
.\mvnw.cmd spring-boot:run  # Applies Flyway V1–V6 migrations and starts on :8080
```

### 3. Smoke Check

```powershell
Invoke-RestMethod "http://localhost:8080/api/v1/health" | Select-Object -ExpandProperty data
Invoke-RestMethod "http://localhost:8080/api/v1/explore/globe" | Select-Object -ExpandProperty data
```

---

## Repository Layout & Specifications

```text
hack/
├── README.md                          # Project overview, backend showcase & quickstart
├── .env.example                       # Environment variable template (no real secrets)
├── HackOrbit_Presentation_v2.pptx     # 11-slide project pitch deck
├── backend/                           # Spring Boot 4 modular monolith + Flyway V1–V6 + tests
├── frontend/                          # React + TypeScript + Three.js 3D Globe client
├── infra/                             # Docker Compose & scheduled cron setup
└── docs/
    ├── assets/                        # Animated SVGs & design reference mockups
    ├── api.md                         # Canonical /api/v1 endpoint & envelope specification
    ├── design.md                      # Domain entities, package boundaries & UX architecture
    ├── task.md                        # Phase-by-phase build checklist
    ├── providers.md                   # AI, search & source adapter quota registry
    ├── knowledgebased.md              # Non-negotiable evidence, truth & security rules
    ├── procedure.md                   # Execution workflow & operational guardrails
    ├── team-split.md                  # 3-member module boundaries & merge checkpoints
    ├── testing.md                     # Acceptance gates & test matrix
    └── demo.md                        # Live judging demo script
```

---

## Team NeuralNexus (`Team ID: 089`)

| Member | Role | Primary Ownership |
|---|---|---|
| **P. Chaithanya Raj** | Team Lead — Core Backend & Platform | Spring Boot Modular Monolith, Flyway `V1`–`V6`, Supabase PostgreSQL, Security, Admin Console |
| **Shaik Sameer Ahmed** | API, Discovery & AI Integration | Permitted Source Adapters (`HackathonSourceAdapter`), Cron Scheduler, Gemini & Academic Search |
| **Shaik Rahimullah** | Frontend & Interactive 3D Globe | React + TypeScript + Tailwind UI, Three.js 3D Earth Explorer, AI Project Lab UI |

---

<div align="center">
  <sub>Built with strict evidence verification, UTC-normalized scheduling, and provider-neutral AI orchestration.</sub>
</div>
