# FEATURES — Flood Operations Decision Support System (FODSS)

Overview
--------
FODSS is an operational, map-first web application that provides situational awareness for flood operations teams by combining live gage feeds, node-stage analytics, and an incident reporting workflow with attachments and notifications. This document extracts discrete, implementable features from the PRD, groups them by category, prioritizes them with MoSCoW, and provides acceptance criteria, technical notes, edge cases, and relative complexity.

Summary (counts)
-----------------
- Total features: 32
- Must have: 16
- Should have: 12
- Could have: 3
- Won't have (this release): 1

Counts by category:
- Mapping & GIS: 4
- Hydrology & Forecasting: 3
- Data Integration & ETL: 3
- Incidents & Attachments: 6
- Authentication & Authorization: 4
- Admin & Lookup: 3
- Inventory & Materials: 1
- Infrastructure & DevOps: 4
- Security & Compliance: 2
- Testing & QA: 2
- Other / Future: 0

Legend
- Priority: Must / Should / Could / Won't
- Complexity: Low / Medium / High
- Third-party: list external deps (ArcGIS, CDEC, SMTP, Redis, etc.)

FEATURE LIST
------------

F1 — Interactive Map Viewer
- Category: Mapping & GIS
- Priority: Must
- Personas: Power users, Managers, Viewers
- Description: Single-page interactive map with Esri-hosted 2D basemaps (topo, imagery), operational overlays (nodes, river profiles, critical facilities), and native widgets provided by `Webgis3-Core` + ArcGIS JS API 4.33.
- Acceptance criteria:
  - Map loads and displays basemap and default overlays.
  - Layer toggles work and overlays fetch data from REST endpoints.
  - Map supports pan/zoom and basic identify for features.
- Technical considerations: ArcGIS license, API key management, integrate `Webgis3-Core`, lazy-load modules, defer heavy layers.
- Edge cases: Basemap rate limiting, offline basemap caching, missing overlay tiles.
- Complexity: High
- Third-party: ArcGIS JS API 4.33, Webgis3-Core

F2 — Map Configuration & Per-App Map URL
- Category: Mapping & GIS
- Priority: Should
- Personas: Admins, Power users
- Description: Per-application map configuration endpoint and UI to load/override initial map state (layers, extents, enabled overlays).
- Acceptance criteria:
  - `GET /service/map/config/{app}` returns JSON map config.
  - Frontend applies config at map load time.
- Technical considerations: Store configs in DB or JSON files; versioning of map configs.
- Edge cases: Invalid configs fall back to default.
- Complexity: Medium
- Third-party: none

F3 — Node-Stage Computation API
- Category: Hydrology & Forecasting
- Priority: Must
- Personas: Power users, Analysts
- Description: Compute node stage and forecast series using `NodeCoefficient`, boundary data, and `Utils.calculateStage()`; expose REST API.
- Acceptance criteria:
  - `GET /service/node/stage/{nodeId}` returns current stage and forecast series JSON.
  - Values match legacy implementation for sample inputs.
- Technical considerations: Numerical stability, caching of coefficients, time-series aggregation.
- Edge cases: Missing coefficients, stale boundary data, division-by-zero.
- Complexity: High
- Third-party: none

F4 — River Profile API
- Category: Hydrology & Forecasting
- Priority: Must
- Personas: Power users
- Description: Provide river profile data (cross-sections, water-surface profiles) for rendering charts and overlays.
- Acceptance criteria:
  - `GET /service/riverprofile/{profileId}` returns structured profile JSON.
  - API supports range queries over time for historical profiles.
- Technical considerations: Data volume, compression/streaming for long series.
- Edge cases: Missing profiles, inconsistent geometry.
- Complexity: Medium

F5 — Gage Data Integration (CDEC)
- Category: Data Integration & ETL
- Priority: Must
- Personas: Power users, Analysts
- Description: Poll/ingest CDEC CSV feeds, parse stage/flow, cache results, and provide/latest & historical endpoints.
- Acceptance criteria:
  - Periodic ingestion job runs and stores latest readings.
  - `GET /service/gage/{gageId}` returns latest reading and time series.
- Technical considerations: Retry/backoff, caching (TTL), rate limits, timezone handling.
- Edge cases: CSV format changes, feed downtime, partial rows.
- Complexity: Medium-High
- Third-party: CDEC

F6 — DataCache / Boundary Data Caching
- Category: Data Integration & ETL
- Priority: Should
- Personas: DevOps, Backend
- Description: Cache boundary files, node coefficients, and other static hydrology datasets to reduce DB and compute load.
- Acceptance criteria:
  - Cache TTL and invalidation mechanism exist.
  - API performance improves when cache hits are present.
- Technical considerations: In-memory cache (Caffeine) or Redis for cluster mode.
- Edge cases: Cache corruption, stale data after updates.
- Complexity: Medium

F7 — Incident Reporting (CRUD)
- Category: Incidents & Attachments
- Priority: Must
- Personas: Power users, Managers
- Description: Create, read, update, soft-delete incidents with fields, ownership, critical facility association, and audit data.
- Acceptance criteria:
  - Authenticated users can create incidents; owner and admins can edit.
  - Soft-deleted incidents are not returned in list APIs.
- Technical considerations: Ownership checks server-side, transactional save with attachments.
- Edge cases: Concurrency on edits, partial saves on attachments failure.
- Complexity: Medium-High

F8 — Attachments Upload & Storage (DB BLOBs)
- Category: Incidents & Attachments
- Priority: Must
- Personas: Power users
- Description: Multipart upload endpoint to store documents/photos as DB BLOBs with metadata; lazy-load binary content to avoid heavy payloads.
- Acceptance criteria:
  - Upload endpoint returns `documentId` and metadata.
  - Download endpoint streams binary content with appropriate headers.
  - BLOBs are not returned by default in list APIs.
- Technical considerations: Max upload size (recommended 50MB — Needs confirmation), streaming upload, DB transaction size, backup implications.
- Edge cases: Interrupted uploads, virus scanning (optional), large BLOB memory usage.
- Complexity: High

<!-- truncated for brevity in copy; full file copied in fodss/docs/FEATURES.md -->
