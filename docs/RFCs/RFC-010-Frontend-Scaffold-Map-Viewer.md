Title: Frontend Scaffold & Map Viewer

Author: FODSS Frontend Team
Status: Proposed

## Purpose

Provide the frontend scaffolding for FODSS and a production-quality Map Viewer page that integrates with the shared mapping package (`Core-WebGis3` / `@webgis/webgis-core`).

## Motivation

Modern frontends using React + Vite improve developer experience and enable reuse of the `Core-WebGis3` mapping primitives used by `lvdash-web`.

## Specification

- Create a React + Vite app scaffold with routing and an app shell.
- Add a `MapViewer` page that consumes `loadDashboardConfig()` and renders the map using `WebGisMap` from `@gei/core-react-components` or the `webgis-core` API.
- Expose a `DashboardConfig` loader that resolves to (in order): `VITE_MAP_CONFIG_URL` → `/service/map/config` → `/map-config.sample.json` → default hardcoded config.
- Implement UI placeholders for map controls, legend, and layer list.

## Acceptance Criteria

- `MapViewer` page exists at `/map` and renders the map using `WebGisMap`.
- `loadDashboardConfig()` is implemented and used by the viewer.
- The app shell has routes for Home, Map, and Incidents.
