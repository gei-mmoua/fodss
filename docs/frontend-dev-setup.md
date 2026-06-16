# Frontend Developer Setup — Vite + React + Webgis3

Purpose
-------
Quick, reproducible developer setup instructions for the `frontend/lvdash-web` project (Vite + React + TypeScript) and guidance for integrating the local `Webgis3-Core` mapping package and ArcGIS API (4.33+).

Prerequisites
-------------
- Node.js 18+ (LTS recommended)
- npm 9+ (or `pnpm`/`yarn` if you prefer)
- Git
- An ArcGIS API key for map services (if required by your WebGIS configuration)
- The `Core-WebGis3` package present at the repository root (see "Core‑WebGis3" below)

Quick start
-----------
1. From the repository root, ensure the Webgis3 package is available. If you received `docs/webgis3/webgis3.zip`, extract it to the repository root as `Core-WebGis3`:

```powershell
Expand-Archive -Path .\docs\webgis3\webgis3.zip -DestinationPath .\Core-WebGis3 -Force
```

or (Linux/macOS):

```bash
unzip docs/webgis3/webgis3.zip -d Core-WebGis3
```

2. Install frontend dependencies and start the dev server:

```bash
cd frontend/lvdash-web
npm ci
npm run dev
```

3. Build and preview production artifacts:

```bash
npm run build
npm run preview
```

If `Core-WebGis3` is a package with its own build step, run `npm ci` and `npm run build` inside `Core-WebGis3` before starting the frontend dev server.

Environment variables
---------------------
The project relies on Vite-style `VITE_` environment variables. Create a `.env.local` in `frontend/lvdash-web` with values similar to:

```
VITE_CONTEXT=/lvdash/
VITE_API_URL=http://localhost:8080
VITE_SSO_URL=http://localhost:7001
VITE_ARCGIS_API_KEY=your-arcgis-api-key-here
```

- `VITE_CONTEXT` — the backend context path (should match Spring Boot `server.servlet.context-path`).
- `VITE_API_URL` — backend host used by the Vite proxy in development.
- `VITE_SSO_URL` — optional SSO target used by the dev proxy for auth routes.
- `VITE_ARCGIS_API_KEY` — ArcGIS REST/API key for map services (if used).

Access these values in code via `import.meta.env.VITE_<NAME>`; only variables prefixed with `VITE_` are exposed to the browser.

Dev server proxy behavior
-------------------------
`vite.config.ts` reads `VITE_CONTEXT`, `VITE_API_URL` and `VITE_SSO_URL` and configures two proxies:
- Requests that start with `${VITE_CONTEXT}api` are proxied to `VITE_API_URL` (use this for most API calls).
- All other top-level paths (outside the `VITE_CONTEXT`) are proxied to the SSO server if `VITE_SSO_URL` is set.

Example axios base URL recommended for dev (in `src/lib/api.ts`):

```ts
import axios from 'axios';
const base = import.meta.env.DEV
  ? `${import.meta.env.VITE_CONTEXT}api`
  : `${import.meta.env.VITE_API_URL}${import.meta.env.VITE_CONTEXT}api`;
export const api = axios.create({ baseURL: base });
```

Core‑WebGis3 integration
------------------------
- The frontend's `package.json` references the local `Core-WebGis3` package via `file:../../Core-WebGis3`. For this to resolve, place or extract the `webgis3` package at the repository root as `Core-WebGis3`.
- The Vite config already sets `server.fs.allow` to permit importing assets from `Core-WebGis3` and sets `optimizeDeps.exclude` for the webgis package so it is not pre-bundled during development (allowing live edits).
- Typical integration steps:
  1. Extract `webgis3.zip` to `Core-WebGis3` (see above).
  2. If `Core-WebGis3` contains a `package.json` and build step, run `npm ci` and `npm run build` inside `Core-WebGis3`.
  3. In the frontend, import modules using the published package name (e.g., `import { createMap } from 'webgis-core'`) or follow the Core-WebGis3 README for exact import paths.
  4. If you change Core-WebGis3 sources, restart the Vite dev server when you notice module resolution or asset loading issues.

ArcGIS JS API (4.33+) tips
-------------------------
- If your map widgets use `@arcgis/core`, install it in the frontend:

```bash
cd frontend/lvdash-web
npm install @arcgis/core
```

- Common imports & API key setup:

```ts
import Map from '@arcgis/core/Map';
import MapView from '@arcgis/core/views/MapView';
import '@arcgis/core/assets/esri/themes/light/main.css';
import esriConfig from '@arcgis/core/config';
esriConfig.apiKey = import.meta.env.VITE_ARCGIS_API_KEY;
```

- If bundling problems occur, add `@arcgis/core` to `optimizeDeps.include` or adjust `optimizeDeps.exclude` in `vite.config.ts`. Prefer lazy/dynamic imports for Map components to keep the initial bundle small.

Map assets and sample data
--------------------------
- The project contains sample geojsons under `web/resources/data` and `frontend/lvdash-web/public` (if present). Copy or symlink data files into `frontend/lvdash-web/public/data` for static serving during dev.
- Use dynamic imports or fetch to load large geojsons asynchronously.

Troubleshooting
---------------
- "Cannot find module 'webgis-core'": ensure `Core-WebGis3` exists at the repo root and run `npm ci` in the frontend.
- "CORS" errors in dev: confirm `VITE_CONTEXT` and `VITE_API_URL` are set and that the dev server proxy is active (`npm run dev`).
- ArcGIS errors: make sure `VITE_ARCGIS_API_KEY` is set and assigned to `esriConfig.apiKey` before creating the `MapView`.

Where to look next
------------------
- Review `frontend/lvdash-web/package.json` and `vite.config.ts` to verify scripts and proxy settings.
- See `RFCs/RFC-020-Frontend-Adaptation.md` for the formal adaptation task list and DoD.

End of frontend setup guide.
