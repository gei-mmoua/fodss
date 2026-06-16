# Conversation Summary (Compressed) — FODSS Modernization

Overview
--------
- Repository: Sacramento County FODSS modernization work.
- Purpose: Modernize backend to Spring Boot + Oracle, frontend to React + Vite + ArcGIS JS API 4.33+, and use `Core-WebGis3` mapping package.

What was done
-------------
- Created `fodss/docs/` with copies of `PRD.md`, `RULES.md`, `FEATURES.md`, and `frontend-dev-setup.md`.
- Added RFCs and an RFC index under `fodss/docs/RFCs/` (RFC-001..RFC-009, RFC-019, RFC-020).
- Extracted `backend/lvdash-api` and examined `frontend/lvdash-web` to use as reference implementations.
- Documented frontend dev setup and WebGis3 integration guidance.

Key decisions & constraints
--------------------------
- Database: Oracle (production) — Oracle XE recommended for dev (no Docker requirement).
- Attachments: Stored as Oracle BLOBs; upload limit adjusted to 50MB in PRD (reference backend currently 11MB).
- Frontend: React 18+, TypeScript, Vite, Tailwind (from `lvdash-web`) + `Core-WebGis3` local package.
- ArcGIS API: Target ArcGIS JS API 4.33+ (use `@arcgis/core` with `esriConfig.apiKey`).
- CI: GitHub Actions recommended; include linting, unit tests, and build verification.

Open issues / next actions
-------------------------
1. RFC-019 adaptation plan: map `lvdash-api` modules → FODSS modules and list required changes.
2. Liquibase baseline: create `db/changelog/changelog-master.xml` and convert `docs/SACCOUNTY_*.sql` into changelogs.
3. RFC-001 implementation: monorepo scaffolding, CI skeleton, code quality tools, and dev Oracle setup docs.
4. Update `backend/lvdash-api` `application.properties` to allow 50MB uploads (implement in a branch).
5. Frontend RFC-020 tasks: add `.env.example`, `MapContainer` components, and frontend CI.

Where to find things
--------------------
- PRD: fodss/docs/PRD.md
- Rules: fodss/docs/RULES.md
- Features: fodss/docs/FEATURES.md
- RFCs: fodss/docs/RFCs/
- Frontend dev guide: fodss/docs/frontend-dev-setup.md

Recommended immediate step
-------------------------
- Create `RFCs/rfc-019-adaptation-plan.md` and a branch `rfc-019/reference-adaptation` containing only non-destructive changes and the plan. This unblocks RFC-001.

If you want, I can start by generating the RFC-019 adaptation plan now.
