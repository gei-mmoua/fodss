# RULES — Flood Operations Decision Support System (FODSS)

Date: 2026-06-15
Sources: `docs/PRD.md`, `docs/FEATURES.md`, `RFCs/RFCS.md`

Purpose
-------
This document defines the authoritative development, architecture, security, testing, and AI-assistance rules for the FODSS modernization project. It is intended to be used by engineers, DevOps, QA, and AI implementers to ensure consistent, secure, and production-ready delivery that matches the product requirements and feature priorities.

Project overview (brief)
-------------------------
 FODSS is a map-first situational awareness application for flood operations that combines live hydrology feeds (CDEC), node-stage analytics, river profile visualization, and an auditable incident reporting workflow with attachments. The modernization targets are: backend -> Spring Boot (Java 17+), frontend -> React + TypeScript integrating `Webgis3-Core` and ArcGIS JS API 4.33, and data persistence in Oracle Database with Liquibase-managed migrations. The target production topology is a single Tomcat instance (WAR packaging) with daily DB backups and a 50MB single-file upload limit.

Core operating rules for AI implementers
---------------------------------------
- Two-phase workflow: Every implementation must follow the `implementation-prompt-template.md` pattern: Phase 1 (Planning — no code) then Phase 2 (Implementation after explicit approval if the prompt requests planning). For RFC-driven work, AI implementers should produce the planning artifact (files to change, sequences, trade-offs) before making code changes unless the RFC explicitly authorizes direct implementation.
- Always respect repository conventions and existing code; prefer small, localized changes over broad rewrites.
- Never commit secrets, API keys, or credentials. If a secret is required for local runs, list it in README and read from env vars; fail gracefully if missing.
- When in doubt, make a reasonable assumption, document it in the `Assumptions` section of the RFC or PR, and proceed. Only ask questions if the ambiguity is critical and blocks safe implementation.
- Use the per-RFC `implementation-prompt-RFC-XXX.md` files for implementation details and the provided `implementation-prompt-template.md` as the standard.

1. Technology stack — confirmed & recommended
-------------------------------------------
Confirmed stack (must):
- Backend: Java 17 (LTS) minimum, Spring Boot 3.x (3.0+). Package as WAR for Tomcat compatibility.
- Frontend: React (18+) with TypeScript (5.x) and Vite for local development/build.
- Frontend: React (18+) with TypeScript (5.x) and Vite for local development/build.
- Frontend reference: `frontend/lvdash-web` (Vite + React + TypeScript + Tailwind). Integrate `docs/webgis3` Webgis3-Core config into the mapping layer and follow component/module patterns from this project when implementing RFC-010.
- Mapping: ArcGIS JavaScript API 4.33 (mandated) + `Webgis3-Core` modules (provided asset).
- Database: Oracle Database (use Oracle XE for local dev or a shared dev Oracle instance); `BLOB` for binary attachments.
- Schema migrations: Liquibase; changelogs stored under `db/changelog/`.
- Build: Maven (recommended) or Gradle for backend; npm/yarn for frontend.
- Dev environment: Local Oracle XE or a shared development Oracle instance; Docker is not required for now.
- Caching: Caffeine in-process; Redis only if cluster mode is required later.
- Testing: JUnit 5 + Testcontainers for backend integration; Jest for frontend unit tests; Cypress or Playwright for E2E; k6 for load tests.
- CI/CD: GitHub Actions recommended; store secrets in GitHub Secrets.
- Observability: Prometheus metrics + Grafana dashboards; structured logging (JSON) via SLF4J/Logback.

Recommended (inferred) versions / tools:
- Java: 17 (minimum); evaluate Java 21+ only with RFC and infra review.
- Spring Boot: latest 3.x stable available at development time.
- Node: LTS (18/20 depending on platform support).
- TypeScript: 5.x series.
- ArcGIS JS API: version 4.33 (explicit requirement).

Mandates and constraints from PRD / Features:
- Single Tomcat deployment (confirmed) for initial production — design for in-memory sessions and sticky sessions not required.
- Single-file upload limit: 50MB.
- Continue storing attachments as DB BLOBs in Phase 1; plan a Phase-2 migration (RFC-017) for object storage if required.

2. Technical preferences and architecture rules
---------------------------------------------
2.1 Project layout
- Root layout (recommended):
  - `backend/` — Spring Boot application (pom.xml or build.gradle)
  - `frontend/` — React + TypeScript (Vite) app
  - `db/changelog/` — Liquibase changelogs
  - `docs/` — PRD, FEATURES, RFCs, runbooks
  - `RFCs/` — RFC documents and implementation prompts
  - `docs/oracle-dev-setup.md` — instructions for local Oracle XE or connecting to a shared dev Oracle instance (no docker-compose required)
- Use package root `com.gei.saccounty` for backend Java packages (preserve original org structure where possible).

2.2 Architecture patterns
- Follow layered architecture: Controllers (API) → Services (business logic) → Repositories (persistence).
- Apply dependency injection (Spring) and prefer transactional service methods for multi-step DB operations.
- Use DTOs at API boundaries and MapStruct to convert between entities and DTOs.
- Keep controllers thin: validation, authorization checks, and orchestration only.
- For business-critical, numerically-sensitive code (node-stage calculations), isolate algorithms in dedicated classes under `service/compute` with comprehensive unit tests and deterministic inputs.

2.3 Naming conventions
- Java / Backend:
  - Packages: `com.gei.saccounty.<module>`
  - Classes: UpperCamelCase (e.g., `IncidentService`, `NodeController`).
  - DTOs: append `Dto` (e.g., `IncidentDto`).
  - Interfaces: `XxxRepository`, `XxxService`.
- Database:
  - Lowercase snake_case for table and column names (e.g., `incidents`, `created_at`).
  - Use plural table names for collections (`users`, `incidents`) and singular for domain objects only in code (`Incident`).
  - Primary keys: `id` (use Oracle NUMBER with sequence/identity or UUID depending on migration strategy). Use `created_by`, `created_at`, `updated_by`, `updated_at` audit columns consistently.
- Frontend:
  - Components: PascalCase for React components (`MapViewer.tsx`).
  - File names: kebab-case or camelCase consistently across the project (`map-viewer/`, `incident-form.tsx`).

2.4 API design
- Base path: `/api/v1/` for versioning. Service endpoints under `/service/` may be proxied to `/api/v1/service/` for consistency.
- Use RESTful resource naming: `GET /api/v1/incidents`, `POST /api/v1/incidents`.
- Use standard HTTP status codes and consistent error payloads: `{ code: string, message: string, details?: object }`.
- OpenAPI (Swagger) must be generated for every new public controller and published as CI artifact.
- Support pagination (`page`, `size`) and filtering for list endpoints. For map overlays support bounding-box and cursor paging.
- For large time-series or profile responses use streaming + gzip compression, and content negotiation.

2.5 Data handling and persistence
- Store attachments as `BLOB` in Oracle for Phase 1; do lazy-load of binary fields to avoid heavy payloads in list responses.
- All DB changes must be via Liquibase changelogs in `db/changelog/` with explicit rollbacks where feasible.
- Use prepared statements for binary streaming (avoid reading entire content into memory).
- Sensitive PII fields must be encrypted at rest if policy requires — document and implement via DB-level or application-layer encryption.

2.6 Caching and performance
- Use Caffeine for in-process caching of coefficients, map configs, and frequently requested small datasets.
- Provide a configuration option to switch to Redis when clustered deployment is required.
- Cache TTLs must be configurable via `application.yml`.
- Node-stage computations and gage ingestion must be cached where appropriate to reduce compute and external fetches.

2.7 Error handling and retries
- Implement structured error codes and exception handlers that map exceptions to meaningful HTTP responses.
- External integrations (CDEC, ArcGIS) must have retry/backoff logic and circuit-breaker patterns for resilience.

3. Security & compliance rules
-----------------------------
3.1 Authentication & session management
- Use Spring Security for authentication and authorization. Default to session-based authentication as per PRD.
- Session cookie settings:
  - `HttpOnly`, `Secure` (require HTTPS), `SameSite=Lax` or stricter.
  - Session expiry: 30 minutes of inactivity.
- Account lockout: lock after 5 failed attempts and require admin reset or time-based cooldown (configurable).
- Password hashing: maintain compatibility with legacy PBKDF2 hashes. New passwords use Argon2 or Bcrypt (configurable) with migration strategy documented (RFC-016).

3.2 Transport & encryption
- Production must use HTTPS with HSTS. No mixed-content requests permitted.
- Store any API keys, credentials, and secrets in a secrets vault (or CI secrets) — never in source.

3.3 Input validation & CSRF
- All user-supplied inputs must be validated server-side and sanitized against injection attacks.
- Enable CSRF protections for state-changing endpoints when using cookies for sessions.

3.4 Rate limiting & abuse protection
- Apply rate limiting to public endpoints and sensitive flows (login, password reset) with configurable thresholds; prefer reverse-proxy rate limiting for production (e.g., NGINX) and app-level throttling for fine-grained control.

3.5 Logging & data protection
- Use structured logs (JSON) and correlation IDs for traceability.
- Mask or redact sensitive fields (passwords, tokens, PII) from logs.
- Keep audit trails for incident create/update/delete with user identity and timestamps.

3.6 Dependency & vulnerability management
- Run SCA on CI for all dependencies (backend + frontend). Block merges for critical vulnerabilities unless a mitigation plan is documented.

4. Development standards & testing
----------------------------------
4.1 Testing strategy
- Unit tests: fast, deterministic, local-only tests for logic.
- Integration tests: use Testcontainers for DB-dependent tests only if a suitable, licensed Oracle container image is available; otherwise use a shared Oracle test instance (e.g., Oracle XE) or a dedicated test DB.
- E2E tests: Cypress or Playwright for UI flows (login, incident create, map load).
- Performance tests: k6 scripts for load testing critical endpoints prior to staging sign-off.
- Security tests: dependency SCA, basic OWASP scans, and manual penetration validation for staging.

4.2 Coverage & quality thresholds
- New code: aim for 70–80% coverage on unit tests. Integration and E2E tests should cover core flows.
- CI must enforce: compilation, unit tests, linter, and SCA checks before allowing merges.

4.3 Code reviews and PRs
- Every PR must include:
  - Short description of change and rationale
  - Linked RFC or issue
  - Test coverage summary
  - Any DB migration changelog references
- PR checklist must be completed before merge: tests pass, lints pass, no secrets, documentation updated.

4.4 Linting & formatting
- Backend: Checkstyle/SpotBugs rules enforced in CI.
- Frontend: ESLint + Prettier with TypeScript rules.
- Enforce commit message style that supports changelog generation (e.g., Conventional Commits).

4.5 Documentation
- Each RFC/feature must include a README describing how to run locally and how to verify the feature.
- API changes must update OpenAPI and sample client usage where relevant.

5. Accessibility, UX & front-end rules
--------------------------------------
- Follow WCAG 2.1 AA for accessibility-critical views (maps, incident forms, admin lists).
- Ensure keyboard navigation and ARIA attributes for interactive map controls.
- Responsive design: must work on common desktop and tablet screen sizes; mobile support for viewing and lightweight reporting.
- Cross-browser: support latest two major versions of Chrome, Edge, and Firefox.
- Avoid breaking visual behavior that harms map usability (avoid blocking layers overlaying core controls).

6. Performance & scalability
----------------------------
- Design for expected initial load: 50–100 concurrent active users; up to 1000 concurrent viewers. Validate via k6 tests and tune caching.
- Use pagination for large feature sets and streaming/gzip for long time-series.
- Profile and optimize expensive node-stage calculations; memoize coefficients and cache results.
- Monitor query performance and add DB indexes for hotspot columns.
- Basemaps: use Esri-hosted basemaps and respect Esri TOS; implement caching strategies and rate-limit retries.

7. Deployment & environment rules
--------------------------------
- Staging must be as production-like as practical (same Tomcat version, DB type, external integrations sandboxed).
- Use environment-specific configuration via Spring profiles and environment variables.
- CI pipeline steps: build, unit tests, integration tests, static analysis (linters and SCA), package artifact, and publish artifact to staging environment on manual gate.
- Backups: daily DB backups that include BLOBs; perform quarterly test restores and document runbook under `docs/`.

8. Implementation priorities, MoSCoW & gating
-------------------------------------------
- Follow the RFC sequence in `RFCs/RFCS.md`. Only start the next RFC after the predecessor meets its Definition of Done.
- MoSCoW mapping is in `docs/FEATURES.md` — P0 features are required for the MVP.
- Quality gates before moving between phases:
  - All unit & integration tests pass
  - Lint and SCA checks pass
  - Migration scripts applied in a test DB and verified
  - Performance smoke test if RFC affects critical path
  - Documentation (README + OpenAPI) updated
- Definition of Done (per RFC/PR): code compiles, tests pass, linting passes, migrations included, README updated, OpenAPI updated (if API changes), PR review approved, and staging deployment smoke checks passed.

9. RFP processing rules
-----------------------
- If RFP documents are provided, process them sequentially and incorporate requirements into `RULES.md` and RFCs without pausing.
- Extract and consolidate cross-RFP requirements into durable rules; mark RFP-specific constraints under a clearly labeled section with the RFP identifier and applicability.
- Record any RFP-derived compliance rules (reporting cadence, timelines, data residency) explicitly and flag them in relevant RFCs.
- Do not halt for approvals between RFPs — proceed until all RFPs are processed. Record assumptions for ambiguous items.

10. Assumptions (documented)
----------------------------
- Production uses a single Tomcat instance (confirmed by stakeholder). If this changes, a new RFC must address session-store and clustering.
- Database in production is Oracle Database and `BLOB` will be used for attachments (Phase 1).
- ArcGIS licensing and API key provisioning is available to devs and CI (stakeholder confirmed access to hosted basemaps).
- Max single-file upload is 50MB (confirmed).
- No special PII retention rules were provided; implementers should follow default public-records guidance unless a stakeholder provides policy.

11. Open questions (actionable)
-------------------------------
- Backup retention windows and exact restore RTO/RPO are not defined — recommend confirming retention policy and RTO/RPO targets before finalizing backup sizing.
- Production sizing (CPU, memory, disk) for the Tomcat host is not provided — recommend a preliminary sizing exercise after RFC-001 and RFC-002 completion.
- Confirm monitoring/alerting owner and PagerDuty/incident routing policy.

12. Definition of Done (project-wide)
-------------------------------------
For a feature or RFC to be considered done it must meet ALL of the following:
- Code builds and unit tests pass locally and in CI.
- Integration tests for DB and external dependencies pass (use Testcontainers where applicable or a shared Oracle test DB).
- Linting and static analysis pass; no high/critical SCA issues without plan.
- Liquibase changelogs included for DB changes with rollbacks where feasible.
- OpenAPI updated for any API changes and published as a CI artifact.
- Documentation updated: README, run instructions, migration notes, and acceptance test steps.
- Performance & E2E smoke-tests for critical flows complete and meet acceptance thresholds.
- PR reviewed and approved by at least one senior engineer and product owner sign-off for behavioral changes.

Appendix — AI behavior checklist
-------------------------------
- Follow `implementation-prompt-template.md` for deliverables and the two-phase approach.
- Prefer small, test-driven changes. Provide design notes and trade-offs in RFCs and PR descriptions.
- Record assumptions in the RFC/PR when making reasonable inferences.
- Never push secrets or credentials to the repo. List required secrets in README and CI.

Document history
----------------
- 2026-06-15 — v1.0 — Initial RULES.md generated from `docs/PRD.md`, `docs/FEATURES.md`, and `RFCs/RFCS.md`.
