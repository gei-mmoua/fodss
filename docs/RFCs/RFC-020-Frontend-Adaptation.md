# RFC-020 — Frontend Adaptation (React + Webgis3-Core)

ID: RFC-020
Title: Frontend Adaptation — Integrate `frontend/lvdash-web` & `Core-WebGis3`

Summary
-------
Formalize the steps needed to adapt `frontend/lvdash-web` to FODSS requirements and the updated tech stack: React 18+, TypeScript, Vite, ArcGIS JS API 4.33+, and `Core-WebGis3` local package.

Goals
-----
- Standardize env vars and provide `.env.example`.
- Ensure `Core-WebGis3` is integrated as a local package and documented.
- Create frontend CI workflow for linting, unit tests, and build.
- Provide lazy-loading guidance for ArcGIS modules and a small set of reusable map components.

Tasks
-----
1. Create `.env.example` mapping `VITE_API_URL`, `VITE_CONTEXT`, `VITE_SSO_URL`, `VITE_ARCGIS_API_KEY`.
2. Verify `vite.config.ts` `server.fs.allow` includes `../../Core-WebGis3`.
3. Add `frontend/.github/workflows/frontend-ci.yml` for lint/test/build.
4. Create a `src/components/map/` set of wrappers: `MapContainer`, `BasemapSwitcher`, `LayerToggle`.
5. Document how to extract and build `Core-WebGis3` in `docs/frontend-dev-setup.md`.

Acceptance Criteria
------------------
- Frontend builds in CI and runs via `npm run dev` locally with `Core-WebGis3` present.
- Example `MapContainer` renders a basemap using `@arcgis/core` and `esriConfig.apiKey`.

DoD
---
- `.env.example` present and populated.
- Reusable map components implemented and unit-tested.
- Frontend CI runs on PRs.
