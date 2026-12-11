# HackOrbit — Development Task Breakdown

**Version:** 2.0 | Check tasks only after acceptance criteria pass.

## Phase 0 — Repository and specification
- [x] Create repository/folder structure from README.
- [x] Add all eight docs and `.env.example`.
- [x] Add `.gitignore`; exclude secrets and local files.
- [x] Record selected AI/search/source providers and their quotas.
**Done:** clean clone has documented setup and no secrets.

## Phase 1 — Backend foundation
- [x] Initialize Spring Boot/Maven.
- [x] Configure PostgreSQL and Flyway.
- [x] Add API response envelope and global errors.
- [x] Add validation, logging and CORS.
- [x] Add `GET /api/v1/health`.
- [x] Implement JWT auth and `USER`/`ADMIN` roles.
**Done:** app starts, migrations run and health/auth tests pass.

## Phase 2 — Opportunity data model, profiles, skills & core APIs
- [x] Migrate `opportunities` (`HACKATHON`, `CONFERENCE`, `COMPETITION`), `skills`, `user_skills`, `saved_opportunities`, `organizations`, `people`, `problem_statements`, `event_sources`, and `event_change_history`.
- [x] Extend `users` table/profile with personal info, bio, avatar, location, interests, and enabled status.
- [x] Add indexes, constraints and Flyway migrations (`V2+`).
- [x] Implement DTOs, repositories and services (including persistence ports for Role 3).
- [x] Implement `/opportunities*`, `/hackathons*`, `/conferences*`, `/competitions*` list/detail/filters (category, location, eligibility, date, reward/prize, eventType, sort).
- [x] Implement `GET /api/v1/explore/globe` & `/explore/filters`.
- [x] Implement `GET /api/v1/opportunities/{id}/calendar` (`Add to Calendar` export).
- [x] Implement profile-skill APIs (`/skills`, `/users/me`, `/users/me/skills`), saved events/preferences, and `GET /api/v1/hackathons/matches` (user-match scoring).
- [x] Seed demo fixtures (`DEMO-IN-001`..`004` plus sample conference & competition).
**Done:** seeded opportunities, profiles, skills, matching, and calendar export work through exact `api.md` contracts.

## Phase 3 — Discovery adapters
- [ ] Define `HackathonSourceAdapter` (supporting `HACKATHON`, `CONFERENCE`, `COMPETITION`).
- [ ] Build source registry and enable/disable controls.
- [ ] Integrate first permitted source.
- [ ] Integrate second permitted source.
- [ ] Integrate third permitted source.
- [ ] Add fixtures, timeouts and per-source rate limits.
- [ ] Normalize and validate extracted records.
- [ ] Persist source provenance.
- [ ] Implement deduplication and uncertain-match review.
**Done:** repeated scans create no duplicates and each opportunity has source evidence.

## Phase 4 — Automatic updates
- [ ] Implement idempotent discovery jobs.
- [ ] Implement internal scheduler endpoints and secret auth (`X-HackOrbit-Scheduler-Token`).
- [ ] Configure Cron schedules: 3h discovery, 6h refresh, 12h deadline check, daily expiry.
- [ ] Compare fields and write change history.
- [ ] Detect cancelled/postponed/completed events with evidence.
- [ ] Add retry/backoff, source isolation and job stats.
- [ ] Trigger research only for new/materially changed records.
**Done:** scheduled scans update database and UI without manual entry.

## Phase 5 — Applications, documents, certificates & developer community (Backend)
- [ ] Add Flyway migrations for `opportunity_registrations`, `registration_documents`, `certificates`, `community_posts`, `community_comments`, `community_reactions`.
- [ ] Implement registration/application APIs (`PENDING`, `APPROVED`, `REJECTED`, `WITHDRAWN`) for hackathons & competitions, plus required-document reference/upload support.
- [ ] Implement My Activity APIs (`GET /users/me/applications`, `GET /users/me/registered-hackathons`).
- [ ] Implement certificate storage, download, public verification (`/certificates/verify/{code}`), and `My Certificates` API.
- [ ] Implement Developer Community APIs (posts, comments, reactions).
**Done:** users can apply with documents, view My Activity & Certificates, and interact in Developer Community.

## Phase 6 — Frontend directory, 3D globe & fixed UI alignment
- [ ] Initialize React/TypeScript/Vite, Tailwind, Router and TanStack Query in `frontend/`.
- [ ] Connect fixed frontend views (Opportunities, Conferences, Competitions, Profile/Skills, My Activity, Certificates, Developer Community, Add to Calendar) to `api.md`.
- [ ] Add Three.js and React Three Fiber 3D globe with licensed Earth texture and attribution.
- [ ] Convert verified lat/lon to markers, clusters, preview panel, and `eventType`/facet filters.
- [ ] Add separate online/unlocated collections, list fallback, keyboard access and reduced-motion behavior.
**Done:** fixed frontend consumes live backend APIs and 3D globe + list fallback work end-to-end.

## Phase 7 — AI research
- [ ] Define provider-neutral LLM and search interfaces.
- [ ] Define typed output schemas.
- [ ] Implement event/official source research.
- [ ] Implement organizer research.
- [ ] Implement sponsor/collaborator research.
- [ ] Implement public professional research for judges/mentors.
- [ ] Extract problem statements and judging criteria.
- [ ] Discover relevant papers and technical docs.
- [ ] Store claims, sources and claim-source links.
- [ ] Implement verification/conflict checks.
- [ ] Build research progress/report UI.
**Done:** evidence-backed report clearly separates facts and recommendations.

## Phase 8 — Problem analysis, A–Z roadmap & AI Project Lab
- [ ] Implement problem analysis preserving official wording and extracting requirements/criteria.
- [ ] Implement exact A–Z stage schema (all 26 stages, `NOT_APPLICABLE` rationale, acyclic dependencies, endpoint references).
- [ ] Adapt roadmap & contextual mentor APIs into **AI Project Lab** (`/project-lab/projects`, `/project-lab/sessions*`, `/project-lab/sessions/{id}/chat`). *(Multi-user team-workspace & OTP APIs skipped per current scope.)*
- [ ] Connect AI Project Lab UI to task progress and contextual AI chat.
**Done:** each selected problem generates a complete A–Z roadmap runnable in AI Project Lab.

## Phase 9 — Notifications+ & Admin console (Users, Opportunities, Sources & Jobs)
- [ ] Upgrade notifications with unread count (`GET /notifications/unread-count`), `mark-all-read`, and `notification_preferences`.
- [ ] Notify saved-event / matched users about deadline, application status, and material changes.
- [ ] Build Admin user management (`GET/PATCH /admin/users`) and Admin opportunity CRUD (`GET/POST/PATCH/DELETE /admin/opportunities`).
- [ ] Build Admin application review (`PATCH /admin/registrations/{id}/status`), source health, discovery/research job monitor, and duplicate review queue.
**Done:** admin can manage users, opportunities, applications, sources & jobs, and users receive configurable alerts.

## Phase 10 — Integration testing & quality gates
- [ ] Complete unit, integration, contract, adapter, AI evaluation, and security tests in `testing.md` (including skills, matching, applications, certificates, community, notifications+, admin users/opportunities).
- [ ] Test desktop/mobile and WebGL fallback.
- [ ] Test AI quota/provider outage and source outage/retry.
- [ ] Verify citations, URLs, UTC/local timestamps, and zero OTP/secret leaks.
**Done:** all critical tests and release gates pass.

## Phase 11 — Deployment & demo readiness
- [ ] Deploy Supabase PostgreSQL, Spring Boot backend, React frontend, and Cloudflare Cron scheduler.
- [ ] Configure CORS, JWT/scheduler secrets, and UTC schedules.
- [ ] Prepare demo fixtures (`DEMO-IN-001`..`004` + conference/competition/community/certificate samples) and backup recording.
**Done:** critical user journey works in deployed environment.

## Hackathon MVP priority
1. Opportunity schema (`HACKATHON`/`CONFERENCE`/`COMPETITION`), profiles/skills & matching.
2. Three permitted source types, deduplication & scheduled refresh.
3. Searchable directory + working 3D globe & list fallback.
4. Applications/documents, My Activity, Calendar export, Certificates & Developer Community.
5. Official event detail + citations + AI event/problem analysis.
6. A–Z roadmap + AI Project Lab.
7. Notifications+ & Admin users/opportunities/sources console.

*(Deferred out of scope for now: OTP verification & multi-user team-workspace APIs.)*

Do not sacrifice evidence quality or API consistency for decorative features.
