# RFC-003 — Core Domain Models & Repositories

ID: RFC-003
Title: Core Domain Models & Repositories

Summary
-------
Implement JPA entities and repository layers for core domain models: `User`, `Role`, `AccessItem`, `Incident`, `Document`, `Node`, `Gage`, `RiverProfile`, and `Material`.

Features / Requirements
-----------------------
- JPA entities annotated for Spring Data JPA
- CrudRepository interfaces and custom queries for common operations
- DTOs for API boundaries and mappers (MapStruct recommended)
- Unit tests for repository CRUD operations

Dependencies
-----------
- RFC-001, RFC-002

Builds on
---------
- RFC-002

Blocks
------
- RFC-004 (auth) and RFC-005 (incidents) until models exist.

Complexity: Medium

Acceptance Criteria
------------------
- Entities compile and map to DB tables created by Liquibase.
- Repository unit tests pass against a shared Oracle test DB or use Testcontainers only when a suitable, licensed Oracle image is available.

Data Models / Schema Changes
---------------------------
- Provide entity classes matching Liquibase DDL, including JPA mappings for `documents` (LOB), `incidents` (`disabled` flag), and `audit` columns.

Implementation Details
----------------------
- Package structure: `com.gei.saccounty.domain`, `...repository`, `...dto`, `...mapper`.
- Use MapStruct for DTO -> entity conversions.
- Provide sample data loader for dev profile.

Testing Strategy
----------------
- Use Spring Boot Test slice for JPA repositories and run integration tests against a shared Oracle test DB. Use Testcontainers only when a suitable, licensed Oracle image is available.

Implementation Prompt
---------------------
See `implementation-prompt-RFC-003.md`.
