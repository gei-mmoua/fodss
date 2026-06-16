# PRD — Flood Operations Decision Support System (FODSS)

Version: 1.1
Date: 2026-06-15
Owner: Product / Technical Analyst

Status: Updated with stakeholder confirmations: ArcGIS licensing confirmed; Esri-hosted 2D basemaps (topo, imagery) will be used; existing iframe will be retired and replaced by `Webgis3-Core` (attachment: webgis3.zip).

Executive summary
-----------------
FODSS is a map-first operational app for county/state flood operations that combines live gage feeds, node-stage calculations, and incident reporting with attachment support. This PRD refines the original analysis into an implementation-ready plan: backend modernization to Spring Boot (Java 17+), frontend as a React SPA using ArcGIS JavaScript API 4.33 integrated with `Webgis3-Core`, and data persistence in Oracle Database with continued DB BLOB storage for documents/photos.

Problem statement & product vision
---------------------------------
Problem: Operations teams lack a single, reliable, low-latency interface that combines live hydrology feeds, map overlays, node-stage analytics, and an auditable incident reporting workflow.
Vision: Provide a highly available, low-latency SPA that is the authoritative situational awareness tool for flood operations — map-first, auditable, and operable under typical emergency loads.

Target users & needs
--------------------
- Power users (Primary): County flood operations analysts — need fast map loading (<1s), reliable node-stage/forecast data, attachment-enabled incident creation, and exportable reports.
- Managers (Secondary): Supervisors who need dashboards, email notifications, and role-based access to incidents and materials.
- Public/Partners (Tertiary): Read-only or limited reporting access depending on role.

Success metrics (confirmed & proposed)
-------------------------------------
- Availability: 99.9% production uptime (confirmed).
- Latency targets (proposed — please confirm): median API latency <200ms; p95 <1s; p99 <2s.
- Concurrency/throughput (confirmed): support 50–100 concurrent active power users; up to 1000 concurrent map viewers; sustained API throughput 50 RPS; burst capacity 200 RPS for 5 minutes.
- Functional parity: 100% of P0 features from existing app implemented.

Scope (in/out)
---------------
Included: Feature parity for map viewing, authentication, incident reporting with attachments, node-stage calculations, gage integration, materials tracking; modernized stack (React + Spring Boot); integrate `Webgis3-Core` for mapping.
Excluded (initial): Migration of BLOBs to external object storage, major UI redesign beyond mapping migration, replacement of external WebGIS data sources.

Confirmed technical constraints & decisions
-----------------------------------------
- ArcGIS licensing: Confirmed — will use Esri-hosted 2D basemaps (topo, imagery).
- Mapping library: ArcGIS JS API 4.33 (supported) + `Webgis3-Core` as the mapping project (provided as webgis3.zip).
- Mapping library: ArcGIS JS API 4.33 (supported) + `Webgis3-Core` as the mapping project (provided as webgis3.zip).
- Frontend reference implementation: `frontend/lvdash-web` — Vite + React + TypeScript + Tailwind CSS. This project integrates `Webgis3-Core` mapping modules (see `docs/webgis3/`) and should be used as the baseline frontend implementation to inform component layout, routing, and map integration.
- Deployment: Continue targeting Tomcat; Spring Boot app will be packaged as WAR for compatibility.
- Data persistence: Oracle Database; keep existing DB schema and BLOB storage for documents/photos. For local development use Oracle XE or connect to a shared dev Oracle instance; Docker is not required for local development.

Key functional requirements (priority)
------------------------------------
P0 (Must):
- Interactive map with Esri basemaps and operational overlays (river profiles, nodes, facilities).
- Auth & user lifecycle: register, login, logout, reset (email), role-based access.
- Incident reporting: create/edit incidents, upload/download attachments, email notifications, soft-delete and audit trail.
- Node & river APIs: node-stage computations and time-series endpoints.
- Gage integration: pull/parse CDEC CSVs and serve latest/series data.

P1 (Should):
- Materials/equipment CRUD and simple reporting.

P2 (Could):
- Optional migration of attachments to object storage, advanced analytics dashboards.

Non-functional & infrastructure requirements
------------------------------------------
- Platform: Java 17+, Spring Boot 3.x, package as WAR for Tomcat. Build with Maven or Gradle; use Liquibase for DB migrations. Target Oracle Database for persistence (Oracle XE for local dev or a shared dev Oracle instance); Docker is not required for local development.
- Frontend: React (latest) + TypeScript recommended, ArcGIS JS 4.33, integrate `Webgis3-Core` modules.
- Sessions & scaling: Single Tomcat deployment (confirmed); local in-memory session store is acceptable. If topology changes to a cluster in future, plan for external session store (Redis) or stateless JWTs.
- Security: HTTPS everywhere (HSTS), secure SameSite session cookies, CSRF protections, input validation, RBAC checks, audit logging for incident create/update/delete, rate limiting on public endpoints, and periodic dependency scanning.
- Backups: DB backups daily, with BLOB-aware strategies and restore playbook; retention policy to be confirmed.
- Monitoring & SLOs: Prometheus/Grafana metrics, alerts for error rate & latency, uptime checks tied to 99.9% SLA.

Performance & acceptance criteria (confirmed)
--------------------------------------------
Targets (confirmed by stakeholder):
- Latency: median <200ms; p95 <1s; p99 <2s.
- Concurrency: 50–100 concurrent active users; up to 1000 concurrent viewers.
- Throughput: sustain 50 RPS typical; handle 200 RPS burst for 5 minutes.
- File upload: max single file 50MB (confirmed).

Security & compliance
---------------------
- Maintain PBKDF2 hashing or migrate to Argon2/Bcrypt for new accounts; keep existing accounts functional.
- Encrypt backups and consider at-rest encryption for BLOBs if required by policy.
- Define PII retention and export rules and whether images are considered public records.

Dependencies & third-party requirements
--------------------------------------
- ArcGIS licensing and Esri basemap access (confirmed).
- External data: CDEC availability and stable endpoints.
- `Webgis3-Core` mapping code (attachment provided) — integrate and test.

Team & skills required
----------------------
- 2 backend engineers (Java/Spring Boot, SQL, Liquibase)
- 1 frontend engineer (React, ArcGIS JS 4.33, TypeScript)
- 1 QA (integration & performance testing)
- 1 DevOps (Tomcat, CI/CD, monitoring)
- Product owner / SME for domain validation

Testing & validation strategy
----------------------------
- Unit tests (JUnit/Jest) with target 70–80% coverage for new code.
- Integration tests for REST endpoints and DB migrations.
- E2E tests for critical flows (login, incident create, map load) with Cypress/Playwright.
- Load/perf tests (k6) validating latency & concurrency targets before staging sign-off.
- Security scans (SCA) and basic penetration tests for staging.

Implementation phases & critical path (MoSCoW)
----------------------------------------------
Critical path (must complete in order):
1. Discovery & API contract design (define REST contracts and mapping integration points).
2. Backend skeleton: Spring Boot app, DB migration strategy, core APIs (auth, incidents, node, gage).
3. Frontend scaffold: React app, integrate `Webgis3-Core`, load Esri basemaps.
4. Feature parity implementation & integration tests.
5. Performance tuning, staging, pilot, production cutover.

Timeline (recommended, adjust by team size):
- Discovery & contracts: 1 week
- Backend core + DB migrations: 2–3 weeks
- Frontend scaffold + map integration: 3–4 weeks
- Feature parity + QA: 2 weeks
- Staging & pilot: 1 week

Risks & mitigations
-------------------
- Risk: ArcGIS licensing or quota limits — Mitigation: confirm license tier early; design for cached basemaps.
- Risk: DB BLOB growth & backups — Mitigation: monitor growth, consider TTL/archive strategy.
- Risk: CDEC endpoint instability — Mitigation: cache feeds and graceful degradation UI.

Open questions (requires answers)
--------------------------------
No outstanding clarifying questions remain for concurrency, upload size, deployment topology, or PII retention; stakeholder confirmed:
- Concurrency: 50–100 concurrent active users.
- Max file upload size: 50MB.
- Deployment topology: single Tomcat instance.
- Legal/PII retention: none required.

-Acceptance & next steps
----------------------
1. Approve timeline and MoSCoW prioritization.
2. I will scaffold the Spring Boot starter and React + `Webgis3-Core` integration on approval.

Implementation RFC mapping
--------------------------
A detailed implementation roadmap is maintained in [RFCs/RFCS.md](../RFCs/RFCS.md). Key P0 features are mapped to RFCs as the primary implementation sequence:

- F1 Interactive Map Viewer: RFC-010
- F3 Node-Stage Computation API: RFC-007
- F4 River Profile API: RFC-008
- F5 Gage Data Integration: RFC-006
- F7 Incident Reporting & F8 Attachments: RFC-005
- F11–F13 Authentication & RBAC: RFC-004

See [RFCs/RFCS.md](../RFCs/RFCS.md) for the full feature→RFC mapping and dependency graph.

Appendix — evidence & references
- `AuthenticationService`: [src/java/com/gei/saccounty/controller/service/AuthenticationService.java](src/java/com/gei/saccounty/controller/service/AuthenticationService.java#L1)
- `IncidentService`: [src/java/com/gei/saccounty/controller/service/IncidentService.java](src/java/com/gei/saccounty/controller/service/IncidentService.java#L1)
- `NodeService`: [src/java/com/gei/saccounty/controller/service/NodeService.java](src/java/com/gei/saccounty/controller/service/NodeService.java#L1)
- `Document` (BLOB handling): [src/java/com/gei/saccounty/entity/Document.java](src/java/com/gei/saccounty/entity/Document.java#L1)

Notes: `webgis3.zip` was provided by stakeholder; include its `Webgis3-Core` modules into the React mapping layer during frontend scaffolding.
