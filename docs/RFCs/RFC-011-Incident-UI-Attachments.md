Title: Incident UI & Attachments

Author: FODSS Frontend Team
Status: Proposed

## Purpose

Define the incident reporting and browsing UI, including attachments upload/download flow and a detail modal integrated with the Map Viewer.

## Specification

- Implement `IncidentList` page showing incidents with status and links to details.
- Implement `IncidentDetailModal` that displays feature properties and attachments; allow file selection for uploads (UI only).
- Integrate map feature clicks to open the Incident detail modal for features that represent incidents.

## Acceptance Criteria

- Clicking a feature in the Map Viewer opens the Incident Detail modal when the feature maps to an incident.
- `IncidentList` page displays sample data and links to details.
- Attachments UI allows selecting files (backend integration to be done in RFC-005 / RFC-017).
