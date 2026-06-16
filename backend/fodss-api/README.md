# FODSS API (backend)

Minimal Spring Boot backend for FODSS used during modernization and as a starting scaffold.

Build & Run (requires JDK 17+ and Gradle):

```bash
cd fodss/backend/fodss-api
./gradlew bootRun
```

Notes:
- Uses in-memory H2 for dev by default. Configure `application-prod.properties` for Oracle.
- This module provides domain entities and Spring Data repositories as a starting point for RFC-003.
