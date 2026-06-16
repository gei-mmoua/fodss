# RFCs — Implementation Roadmap (FODSS)

Overview
--------
This document lists RFCs in strict, sequential implementation order. Each RFC is intended to be implemented only after its predecessors are complete. The sequence prioritizes foundational backend services, data and schema migrations, core APIs, authentication/authorization, and then frontend mapping/UI work.

Implementation Order Summary
----------------------------
1. RFC-001: Project Foundation & Build — creates build system, CI skeleton, Liquibase, and project structure.
2. RFC-002: Database Schema & Migrations — formalize schema, add Liquibase changelogs, seed lookup data.
3. RFC-003: Core Domain Models & Repositories — implement entities: User, Role, Incident, Document, Node, Gage.
4. RFC-004: Authentication & RBAC — session-based auth, lockout policy, password hashing, registration, reset.
5. RFC-005: Incidents & Attachments API — CRUD, BLOB upload/download, soft-delete, audit trail.
6. RFC-006: Gage Integration & Data Ingestion — CDEC fetcher, parser, ingestion jobs, caching.
7. RFC-007: Node-Stage Computation API — Node stage calc, coefficients, forecast series.
8. RFC-008: River Profile & Hydrology APIs — river profiles, cross-sections, historical series.
9. RFC-009: Map Configuration & Tiles API — per-app map config, overlays, map endpoints.
10. RFC-010: Frontend Scaffold & Map Viewer — React + Webgis3-Core integration, basemap, overlays.
11. RFC-011: Incident UI & Attachments — incident create/edit UI, upload/download flow.
12. RFC-012: User Admin UI & RBAC Management — admin user/role management pages.
13. RFC-013: Materials & Inventory — materials CRUD and reporting.
14. RFC-014: Monitoring, CI/CD, Backups & Restore Playbooks — metrics, dashboards, backup scripts.
15. RFC-015: Performance & Load Testing — load testing harness and tuning guidance.
16. RFC-016: Security Hardening & SCA — CSP, rate limiting, SCA integration, password migration.
17. RFC-017: Attachment Migration to Object Storage (Phase 2) — optional migration plan and tooling.
18. RFC-018: Advanced Analytics Dashboards — future analytics features.
19. RFC-019: Reference Backend Implementation — designate the `backend/lvdash-api` project as the canonical reference implementation for backend modernization guidance (informational).
20. RFC-020: Frontend Adaptation — adapt `frontend/lvdash-web` and `Core-WebGis3` to FODSS requirements (mapping, Vite, and asset rules).
21. RFC-021: Map Integration — integrate `@webgis/webgis-core` and provide `DashboardConfig` loader for the FODSS frontend.
22. RFC-022: Frontend UI Expansion — implement Map Viewer, Incident List, Incident Detail/Attachments UI.

Reference Implementation (Informational)
----------------------------------------
- RFC-019: Reference Backend Implementation — designate the `backend/lvdash-api` project (provided archive `lvdash-api.zip`) as the canonical reference implementation for backend modernization guidance. RFC-019 is informational: teams must review the codebase for architecture, datasource, security, and controller patterns and produce adaptation plans that map lvdash modules to FODSS modules before implementing RFC-001..RFC-005.


Dependency Table (textual graph)
--------------------------------
- RFC-001 -> RFC-002 -> RFC-003 -> RFC-004 -> RFC-005 -> RFC-011
- RFC-003 -> RFC-006 -> RFC-007 -> RFC-008 -> RFC-009 -> RFC-010 -> RFC-011
- RFC-002 -> RFC-014 -> RFC-015
- RFC-004 -> RFC-012
- RFC-005 -> RFC-017
- RFC-014 -> RFC-016

Feature → RFC mapping
---------------------
This mapping aligns `docs/FEATURES.md` and `docs/PRD.md` to ensure each feature is planned into the RFC sequence. If you need a different grouping, update this table before implementation begins.

- F1 Interactive Map Viewer: RFC-010
- F2 Map Configuration & Per-App Map URL: RFC-009
- F3 Node-Stage Computation API: RFC-007
- F4 River Profile API: RFC-008
- F5 Gage Data Integration (CDEC): RFC-006
- F6 DataCache / Boundary Data Caching: RFC-006
- F7 Incident Reporting (CRUD): RFC-005
- F8 Attachments Upload & Storage (DB BLOBs): RFC-005
- F9 Photo Processing & EXIF Metadata: RFC-011
- F10 Email Notifications (SMTP): RFC-004 (accounts) + RFC-005 (incident events)
- F11 Authentication (Session-based): RFC-004
- F12 Registration & Password Reset: RFC-004
- F13 Role-Based Access Control (RBAC): RFC-004
- F14 User Management Admin UI: RFC-012
- F15 Lookup Data & Agency Endpoints: RFC-002 (seed) + RFC-003 (APIs)
- F16 Materials & Equipment Inventory CRUD: RFC-013
- F17 Build & Packaging (Maven/Gradle, WAR): RFC-001
- F18 CI/CD Pipeline & Deployment Scripts: RFC-001
- F19 Monitoring, Metrics & Alerting: RFC-014
- F20 Backup & BLOB-aware Restore Playbook: RFC-014
- F21 Security Hardening: RFC-016
- F22 Password Hash Migration Strategy: RFC-016
- F23 Unit & Integration Tests: RFC-001 (baseline) + each RFC includes tests
- F24 E2E & Load Testing: RFC-015
- F25 Soft Delete & Audit Trail (entity-level): RFC-003 + RFC-005
- F26 API Documentation / OpenAPI Contract: RFC-001 (baseline) + per-RFC OpenAPI
- F27 Attachment Object Storage Migration (Phase 2): RFC-017
- F28 Developer Local Dev Setup (Oracle XE): RFC-001
- F29 Rate Limiting & Abuse Protection: RFC-016
- F30 Basemap Caching / CDN Integration: RFC-010 + RFC-014
- F31 Attachment Retention & Archival Policy: RFC-014
- F32 Advanced Analytics Dashboards: RFC-018

Critical path
-------------
- Foundation (RFC-001) and Schema (RFC-002) are blocking all backend work.
- Core models (RFC-003) enable auth and incident APIs (RFC-004 and RFC-005).
- Frontend mapping (RFC-010) depends on backend mapping APIs (RFC-009) and core APIs for incidents.

Ordering constraints
--------------------
- No RFC may be implemented in parallel: each RFC's acceptance criteria must be satisfied and merged before starting the next.
- Each RFC's implementation must include DB migrations, tests, and README instructions to verify locally.

Next steps
----------
- Create RFC documents RFC-001 through RFC-018 with details and implementation prompts.
