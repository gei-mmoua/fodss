Title: Frontend UI Expansion — Map Viewer, Incidents, Attachments

Author: FODSS Frontend Team
Status: Proposed

## Purpose

Define the next set of frontend pages and UI components that depend on the map integration defined in RFC-021. This RFC sequences the UI work needed to provide an operational incident reporting and browsing experience.

## Scope

- Map Viewer page (map-centric landing page)
- Incident List and detail modal (create, view, edit)
- Attachment upload/download flow integrated with incident detail
- User/Admin pages hooks for RBAC (stubs until RFC-012 is implemented)

## Implementation

1. Implement Map Viewer page that consumes `loadDashboardConfig()` and renders the `WebGisMap` with popups wired to modals.
2. Implement Incident List page that queries backend API and links to map features where appropriate.
3. Implement an Incident Detail modal that displays properties and attachments. Use the `LeveeFeatureDetail` pattern from `lvdash-web` as a reference.
4. Add basic navigation and layout wiring in the app shell so pages are discoverable.

## Acceptance Criteria

- Map Viewer page renders using the Core-WebGis3 config and shows sample layers.
- Clicking a feature opens an Incident Detail modal when the feature maps to an incident.
- Attachments can be selected for upload in the detail modal (UI only); the backend integration is implemented later.
