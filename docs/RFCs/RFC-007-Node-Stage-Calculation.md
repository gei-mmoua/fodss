# RFC-007 — Node-Stage Computation API

ID: RFC-007
Title: Node-Stage Computation API

Summary
-------
Implement the Node Stage calculation logic (coefficients, flows), provide an API to compute stage predictions for nodes, and include historical series-based baseline estimators.

Features / Requirements
-----------------------
- `POST /service/nodes/{id}/compute` — compute predicted stage given coefficients and flow inputs
- Use caching for repeated queries
- Provide bulk endpoints for batch computation

Dependencies
-----------
- RFC-003, RFC-006

Builds on
---------
- RFC-006

Blocks
------
- RFC-008 (river profile) uses node computations

Complexity: High

Acceptance Criteria
------------------
- Computation service returns expected numeric outputs for known inputs (unit-tested with sample data).

Implementation Details
----------------------
- Provide service layer with pluggable coefficient providers; default reads coefficients from DB.
- Expose computation as a REST API and an internal service for cross-use by UI or batch jobs.

Testing Strategy
----------------
- Unit test mathematical correctness; integration tests using a sample dataset.

Implementation Prompt
---------------------
See `implementation-prompt-RFC-007.md`.
