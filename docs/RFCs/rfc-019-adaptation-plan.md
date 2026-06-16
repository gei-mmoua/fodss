# RFC-019 Adaptation Plan — Map `lvdash-api` → FODSS

Purpose
-------
Produce a non-invasive adaptation plan that maps modules, controllers, datasources, and config from the reference `lvdash-api` project to the FODSS target layout and Oracle environment. This plan enables the team to reuse safe components and identify rewrite candidates.

Scope
-----
- Inventory `lvdash-api` packages and major classes.
- Map DataSource and environment variable conventions to FODSS.
- Highlight missing Liquibase changelogs and DB migration tasks.
- Identify upload settings, security, and other configuration differences.
- Produce an actionable branch + checklist for safe adaptation.

Inventory (high-level)
----------------------
- Package root: `gov.ca.water.lvdash` — controllers, services, utilities.
- Notable files:
  - `DataSourceConfig.java` — multiple Oracle data sources (`session`, `ucip`, `li`, `sder`, `fems`) created from environment variables `SPRING_DATASOURCE_*`.
  - `application.properties` — server context `/lvdash`, multipart upload limits currently `11MB`.
  - `build.gradle` — Spring Boot 3.2.5, Java 21, `ojdbc8` dependency.
  - Utilities: `ShapefileUtil.java`, `KMLUtil.java`, geo helpers in `utilities` package.
  - `StandardController.java` and many controllers under root package.

Mapping to FODSS
----------------
- Package renaming: `gov.ca.water.lvdash.*` → `com.gei.saccounty.*` (FODSS canonical package root).
- Datasource mapping:
  - Keep the multi-datasource pattern but consolidate sources where FODSS does not need duplicates.
  - Map `SPRING_DATASOURCE_SESSION_URL` → `SPRING_DATASOURCE_URL` or per-DS names used in FODSS; define `application.yml` profiles for `dev`, `test`, `prod`.
  - Use `DataSourceConfig` as a reference implementation; refactor into `com.gei.saccounty.config.DataSourceConfig` and replace System.getenv() with Spring `@Value`/`Environment` properties.
- Upload limits: bump `spring.servlet.multipart.max-file-size` and `max-request-size` to `50MB` in FODSS `application.properties`/`application.yml` and ensure `lvdash-api` tests with that value.
- Security: `lvdash-api` uses Spring Security starter; extract `SecurityConfig` patterns and adapt to FODSS's RBAC model. Prefer using roles `ROLE_ADMIN`, `ROLE_USER`.
- Geometry/Geo tools: reuse `ShapefileUtil`/`KMLUtil` code where compatible; ensure transitive geotools dependencies exist and are licensed for use.

Liquibase / DB Migration
------------------------
- `lvdash-api` does not provide Liquibase changelogs in the archive. Tasks:
  1. Create `db/changelog/changelog-master.xml` in repo and include an initial `baseline` changeSet.
  2. Convert DDL from `docs/SACCOUNTY_*.sql` into changeSets and apply in order.
  3. Add changeSets to create `users`, `roles`, `incidents`, `documents`, `nodes`, `gages`, and lookup tables.
  4. Add rollback statements where feasible.

Compatibility notes
-------------------
- Java 21 in `lvdash-api` vs FODSS target: choose Java 17 or 21 per org policy. If selecting Java 17, adjust `build.gradle`/`pom.xml` and recompile.
- `ojdbc8` is present; ensure artifact coordinates and licensing comply with Oracle distribution policy. Use `ojdbc8` or `ojdbc11` as required by chosen JDK.

Safe adaptation branch & checklist
--------------------------------
Branch: `rfc-019/reference-adaptation`

Checklist (non-invasive steps only):
1. Add `fodss/docs/RFCs/rfc-019-adaptation-plan.md` (this file).
2. Create `rfc-019/reference-adaptation` branch.
3. In branch, add only docs and `application.properties` example changes (no runtime behavior changes): update property examples (comment) to show `50MB` and Oracle-friendly env var names.
4. Run a non-destructive build (`./gradlew assemble` or `mvn -DskipTests package`) to ensure compile success.
5. Produce a mapping table of controllers → FODSS endpoints and a list of reusable classes.

Follow-up tasks (require new RFCs or branches)
--------------------------------------------
- Add Liquibase changelogs (RFC-002).
- Refactor `DataSourceConfig` to use Spring `@ConfigurationProperties` and centralized property file (minor code changes require a follow-up RFC).
- Update upload limits in a separate branch for RFC-005.

Acceptance Criteria
------------------
- `rfc-019/reference-adaptation` branch exists with adaptation plan and notes.
- `lvdash-api` compiles on the build agent with minimal changes (docs-only branch still compiles without modified source code).
- Mapping table of modules and controllers is available in `fodss/docs/RFCs/`.
