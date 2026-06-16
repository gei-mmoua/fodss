# RFC-005 — Incidents & Attachments API

ID: RFC-005
Title: Incidents & Attachments API

Summary
-------
Provide CRUD APIs for incidents and support attachment uploads (BLOBs) stored in Oracle. Attachments include metadata and original filename. Upload limit: 50MB per file. Support streaming downloads and content-disposition headers.

Features / Requirements
-----------------------
- `POST /service/incidents` — create incident with optional attachments
- `GET /service/incidents/{id}` — retrieve incident and attachment metadata
- `GET /service/incidents/{id}/attachments/{aid}` — stream attachment
- `DELETE (soft)` and `PUT` update endpoints
- Attachments stored as Oracle `BLOB` with metadata: `file_name`, `mime_type`, `size`, `uploaded_by`, `uploaded_at`.
- Audit trail entries for attachment add/remove.

Dependencies
-----------
- RFC-001..RFC-004

Builds on
---------
- RFC-003 (models), RFC-004 (auth)

Complexity: Medium

Acceptance Criteria
------------------
- File uploads of up to 50MB succeed and are retrievable.
- Downloads set `Content-Disposition` and correct `Content-Type`.
- Tests cover streaming behavior and error cases (missing attachment, permission denied).

Implementation Details
----------------------
- Use Spring `MultipartFile` handling; configure `spring.servlet.multipart.max-file-size=50MB` and `max-request-size=100MB`.
- For streaming downloads, use `ResponseEntity<Resource>` with `InputStreamResource` mapping the blob stream.
- For large files, ensure server uses streaming and avoids loading entire blob into memory.

Security
--------
- RBAC: only authorized users may upload or delete attachments.
- Scan for common upload attacks: filename sanitization, mime-type mapping.

Testing Strategy
----------------
- Integration tests for upload & download. Use an in-memory mock of blob storage for unit tests; integration tests run against Oracle test DB.

Implementation Prompt
---------------------
See `implementation-prompt-RFC-005.md`.
