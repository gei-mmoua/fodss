# RFC-019 — Reference Backend Implementation (Informational)

ID: RFC-019
Title: Reference Backend Implementation — `lvdash-api`

Summary
-------
Document the approach to use the provided `backend/lvdash-api` project (extracted from `lvdash-api.zip`) as the canonical reference implementation for backend modernization. This RFC requires a non-invasive analysis and an adaptation plan before adopting code from the reference.

Background
----------
The `lvdash-api` project is a Spring Boot 3.x application (Java 21 in the provided archive) that implements many features similar to FODSS. It includes controllers, services, and configuration for multi-datasource environments, and an example front-end context path `/lvdash`.

Goal
----
Produce an adaptation plan (artifact: `RFCs/rfc-019-adaptation-plan.md`) that maps `lvdash-api` packages, controllers, and datasource configuration to the FODSS target package layout and Oracle-based environment. The adaptation plan is mandatory before any code is merged.

Tasks
-----
1. Inventory `lvdash-api` modules and packages (`gov.ca.water.lvdash.*`) — list controllers, services, and data access layers.
2. Identify environment differences: Java version, upload limits, datasource properties, security config.
3. Produce mapping of `lvdash-api` modules → `com.gei.saccounty` (FODSS) modules.
4. Highlight reusable components vs components that require rewrite.
5. Identify missing Liquibase changelogs and propose migration steps.
6. Create a branch `rfc-019/reference-adaptation` containing only documentation and minor non-invasive changes (e.g., update `application.properties` examples to Oracle-friendly values).

Acceptance Criteria
------------------
- A complete `RFCs/rfc-019-adaptation-plan.md` exists covering steps 1–5.
- The plan is verified by a non-destructive build of `backend/lvdash-api` and by running smoke tests (compile + basic start without DB migration).

DoD
---
- Plan reviewed and accepted by the team.
- No direct production code changes are permitted in `backend/lvdash-api` without a follow-up RFC.
