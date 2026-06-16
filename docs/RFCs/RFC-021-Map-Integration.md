Title: Map Integration — Use Core-WebGis3 and @webgis/webgis-core

Author: FODSS Frontend Team
Status: Proposed

## Purpose

This RFC defines how the FODSS frontend will integrate the shared mapping library (Core-WebGis3) and the `@webgis/webgis-core` package. It standardizes the `DashboardConfig` JSON shape consumed by the UI and documents developer workflow for local development using the local `Core-WebGis3` package.

## Motivation

Re-use the existing, proven mapping utilities from `Core-WebGis3` used by `lvdash-web` to accelerate the FODSS map viewer and ensure consistent behavior across projects.

## Specification

- Add `@webgis/webgis-core` as a local dependency in the frontend package.json: `file:../../Core-WebGis3`.
- In Vite dev config, exclude `@webgis/webgis-core` from `optimizeDeps` and add `server.fs.allow` to include `../../Core-WebGis3` so assets and live edits work.
- Provide a `loadDashboardConfig(): Promise<WebGisConfig>` loader in the frontend that returns the map configuration JSON.
- Use `WebGisMap` (from `@gei/core-react-components`) or the `webgis-core` APIs to render the map and wire feature-click callbacks to show popups/modals.

### DashboardConfig JSON

The `DashboardConfig` should be a `WebGisConfig`-compatible object. Minimal example (illustrative):

```json
{
  "provider": "Esri",
  "view": { "center": [-121.4944, 38.5816], "zoom": 10 },
  "layers": [{ "id": "floodzones", "type": "feature", "url": "https://.../FeatureServer/0" }]
}
```

## Backwards Compatibility

This RFC is additive. Existing pages that build ArcGIS objects directly should be migrated gradually to consume `loadDashboardConfig()` and render via `WebGisMap`.

## Acceptance Criteria

- The FODSS frontend installs `@webgis/webgis-core` as a local dependency and the dev server runs without module resolution errors when `Core-WebGis3` is present at the repository root.
- A `loadDashboardConfig()` loader is present and returns a `WebGisConfig` object.
- The map viewer uses the `WebGisMap` component or equivalent `webgis-core` wiring and responds to feature clicks with a callback.
