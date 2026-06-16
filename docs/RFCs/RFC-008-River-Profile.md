# RFC-008 — River Profile & Hydrology APIs

ID: RFC-008
Title: River Profile & Hydrology APIs

Summary
-------
Expose river profile data and cross-section APIs, including historical series, cross-section geometries, and aggregated stats used by the map viewer.

Features / Requirements
-----------------------
- `GET /service/river-profiles/{id}` — profile metadata and cross-sections
- `GET /service/river-profiles/{id}/cross-sections/{csid}` — cross-section geometry
- Integration with Node stage computations

Dependencies
-----------
- RFC-003, RFC-007

Complexity: Medium

Acceptance Criteria
------------------
- APIs return geometry and metadata suitable for frontend mapping.

Implementation Details
----------------------
- Store geometry as GeoJSON or Oracle SDO where appropriate; translate to GeoJSON for API consumers.

Testing Strategy
----------------
- Integration tests and sample fixtures that validate geometry responses.

Implementation Prompt
---------------------
See `implementation-prompt-RFC-008.md`.
