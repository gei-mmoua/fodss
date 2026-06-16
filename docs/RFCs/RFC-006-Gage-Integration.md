# RFC-006 — Gage Integration & Data Ingestion

ID: RFC-006
Title: Gage Integration & Data Ingestion

Summary
-------
Implement scheduled ingestion jobs to fetch gage and stage data from CDEC or other remote sources, parse CSV/JSON feeds, persist to `gages` and `gage_series` tables, and expose lightweight cache-backed APIs for recent values.

Features / Requirements
-----------------------
- Scheduled job (Quartz or Spring @Scheduled) for periodic fetches
- Parsers for CSV/JSON CDEC feeds
- Cache recent gage values with Caffeine
- Expose API `GET /service/gages/{id}/series?from=&to=`

Dependencies
-----------
- RFC-001..RFC-003

Builds on
---------
- RFC-003

Blocks
------
- RFC-007 (node-stage) until gage data available

Complexity: Medium

Acceptance Criteria
------------------
- Scheduled jobs run and persist sample gage series to DB.
- API returns recent gage values within acceptable latency.

Implementation Details
----------------------
- Use Spring `@Scheduled` with configurable cron for fetch frequency.
- Use `RestTemplate` or `WebClient` for external fetching with retry/backoff.

Testing Strategy
----------------
- Unit tests for parsers and cache behavior; integration tests for job end-to-end.

Implementation Prompt
---------------------
See `implementation-prompt-RFC-006.md`.
