FODSS Liquibase changelogs
=========================

This folder contains Liquibase changelogs for FODSS. The master `changelog-master.xml` references the original schema SQL files located in `docs/` (reference files).

To apply changelogs locally (requires Liquibase CLI and Oracle JDBC driver):

```powershell
cd <repo-root>
.\fodss\scripts\run-liquibase.ps1 -Action update
```

To rollback the last changeset:

```powershell
.odss\scripts\run-liquibase.ps1 -Action rollbackCount 1
```

Notes:
- The changelogs reference SQL files in `docs/` because those files are the canonical reference. If you prefer, copy relevant SQL into this folder and update the master changelog to reference local files.
