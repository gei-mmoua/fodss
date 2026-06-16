# RFC-002 — Database Schema & Migrations

ID: RFC-002
Title: Database Schema & Migrations

Summary
-------
Formalize the existing database schema into Liquibase changelogs, add initial entity tables and lookup seeds, and provide migration scripts for the existing schema extracted from `docs/SACCOUNTY_*.sql`. Ensure migrations are idempotent and include test data for development.

Features / Requirements
-----------------------
- Convert SQL schemas into Liquibase changelogs.
- Create initial tables: `users`, `roles`, `access_items`, `incidents`, `documents`, `nodes`, `gages`, `river_profiles`, `materials`.
- Seed lookup tables with initial data (agencies, incident types).
- Provide rollback scripts and testing instructions.

Dependencies
-----------
- RFC-001 (foundation must exist for Liquibase integration)

Builds on
---------
- RFC-001

Blocks
------
- RFC-003 and any work requiring schema.

Complexity: High

Acceptance Criteria
------------------
- Liquibase can apply the master changelog to an empty Oracle Database (e.g., XE or shared dev instance) and produce the schema.
- Seed data inserted and queries return expected counts.
- Rollback test demonstrates change removal.

Data Models / Schema Changes
---------------------------
- Provide DDL for all tables with PKs, FKs, indexes, and necessary constraints.
- `documents` stores binary attachments as Oracle `BLOB` with metadata columns.
- `incidents` includes `disabled` boolean for soft-delete and audit columns (`created_by`, `created_at`, `updated_by`, `updated_at`).

Implementation Details
----------------------
- Store changelogs in `db/changelog/` within the repo and reference in `liquibase.properties`.
- Provide SQL scripts for manual verification referencing original `docs/SACCOUNTY_*.sql`.

Testing Strategy
----------------
- Use a local Oracle XE or a shared Oracle test DB to run migrations in CI as a test step; docker is not required for now.
- Provide sample data and integration tests that run against the shared Oracle test DB. Use Testcontainers only if a suitable, licensed Oracle image is available.

Implementation Prompt
---------------------
See `implementation-prompt-RFC-002.md`.
