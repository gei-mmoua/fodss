# FODSS — Modernized Workspace

This folder contains the FODSS modernization artifacts and the new canonical repo surface. Reference code (legacy) remains in the top-level repository but all new work should occur under this `fodss/` folder.

Contents
--------
- `db/changelog/` — Liquibase changelogs referencing original SQL schema files (reference-only).
- `docs/` — PRD, RFCs, and development guides.
- `liquibase.properties` — convenience properties for local Liquibase runs (adjust for your environment).

Quick start
-----------
1. Ensure `Core-WebGis3` and referenced SQL files exist in the repo root (`docs/` and `Core-WebGis3`).
2. Adjust `fodss/liquibase.properties` to point at your Oracle dev instance.
3. Run Liquibase:

```bash
cd fodss
liquibase --defaultsFile=liquibase.properties update
```

Development
-----------
All code changes should be created under `fodss/` and reviewed as part of RFCs.
