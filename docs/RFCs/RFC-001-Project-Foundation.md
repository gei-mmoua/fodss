# RFC-001 — Project Foundation & Build

ID: RFC-001
Title: Project Foundation & Build

Summary
-------
Set up the monorepo build scaffolding for the modernized FODSS project, choosing Maven (or Gradle) for backend and Vite for frontend. Provide CI skeleton, code formatters, linters, and a baseline `README.md` for local development. Add Liquibase integration and dev DB setup instructions for Oracle XE or a shared dev Oracle instance (docker not required).

Features / Requirements
-----------------------
- Initialize Maven multi-module project (`backend/`, `frontend/`).
- Add `pom.xml` or `build.gradle` with Java 17, Spring Boot 3.x dependencies.
- Add `frontend/` scaffold with React + TypeScript and Vite.
-- Add `liquibase` baseline and `db/changelog` folder.
- CI skeleton (GitHub Actions) for build/test pipeline.
- Add code quality tools: Checkstyle/SpotBugs, ESLint, Prettier.
- Provide guidance for local Oracle XE or connecting to a shared dev Oracle instance (no docker-compose required).

Dependencies
-----------
- None (foundation step).

Builds on
---------
- N/A

Blocks
------
- All other RFCs until complete.

Complexity: Medium

Acceptance Criteria
------------------
- `mvn -T 1C -DskipTests package` produces artifact(s).
- `npm run build` in `frontend/` builds the frontend scaffold.
- Local dev instructions allow developers to connect to Oracle XE or a shared dev Oracle instance and apply migrations.
- CI workflow triggers on PRs and runs unit tests.

API Contracts
-------------
- N/A

Data Models / Schema Changes
---------------------------
- Add initial Liquibase master changelog file: `changelog-master.xml` referencing an empty baseline.

Implementation Details
----------------------
- File structure:
  - backend/
    - pom.xml
    - src/main/java/...
    - src/test/java/...
    - src/main/resources/application.yml
  - frontend/
    - package.json
    - src/
    - vite.config.ts
  - db/
    - changelog/
    - (no docker folder required)
  - .github/workflows/ci.yml
  - docs/oracle-dev-setup.md
- Provide minimal sample controller in backend to verify build.
- Provide a minimal React page showing "FODSS Starter".
 - Provide a minimal React page showing "FODSS Starter".
 - If a user-supplied backend archive is provided (e.g., `lvdash-api.zip`), use it as the baseline backend project. Extract its contents into `backend/lvdash-api`, verify `pom.xml`/`build.gradle`, adjust `application.yml` for Oracle DB, and align its Liquibase changelogs with `db/changelog/` in the repo.
 - If a user-supplied frontend project is provided (e.g., `frontend/lvdash-web`), use it as the baseline frontend. Extract it into `frontend/lvdash-web`, verify `package.json`, `vite.config.ts`, `tsconfig.json`, and `tailwind.config.js` (if present). Integrate `docs/webgis3` mapping configuration (Webgis3-Core) into the frontend build and produce a short frontend adaptation plan mapping components/routes to FODSS features.

Reference backend guidance
--------------------------
- See RFC-019 (Reference Backend Implementation) for the formal guidance to use `backend/lvdash-api` as the example baseline. Implementers must produce an adaptation plan that maps lvdash packages, controllers, and datasource usage to the FODSS package layout and migration strategy before making invasive changes.

Testing Strategy
----------------
- Unit test sample for backend and frontend.
- CI runs unit tests and lints.

Implementation Prompt
---------------------
See `implementation-prompt-RFC-001.md` for AI implementer instructions.
