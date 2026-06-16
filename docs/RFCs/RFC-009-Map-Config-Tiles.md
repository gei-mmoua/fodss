# RFC-009 — Map Configuration & Tiles API

ID: RFC-009
Title: Map Configuration & Tiles API

Summary
-------
Create APIs and storage for per-application map configurations (basemaps, overlays, layers), provide endpoints for tile metadata, and support dynamic overlay generation.

Features / Requirements
-----------------------
- Store per-app map config JSON in DB or repository
- `GET /service/maps/{app}/config` returns map config JSON
- Support tile metadata endpoints and raster overlay config

Dependencies
-----------
- RFC-003

Complexity: Low-Medium

Acceptance Criteria
------------------
- Frontend can fetch a map config and render the configured overlays.

Implementation Details
----------------------
- Provide a MapConfig entity and repository.
- Store heavy assets in `/web/resources/data/` and serve them via static endpoints or CDN.

Implementation Prompt
---------------------
See `implementation-prompt-RFC-009.md`.
