# RFC-004 — Authentication & RBAC

ID: RFC-004
Title: Authentication & RBAC

Summary
-------
Implement session-based authentication, registration, password reset with email, lockout policy (>=5 failed attempts), and role-based access control enforcement for endpoints.

Features / Requirements
-----------------------
- `POST /service/auth/login` — create session
- `POST /service/auth/logout` — invalidate session
- `GET /service/auth/isloggedin` — session check
- `POST /service/auth/register` — create user + send confirmation email
- Password reset flow with expiring token
- Lockout after configurable failed attempts
- RBAC middleware for endpoints using annotations or filters

Dependencies
-----------
- RFC-001, RFC-002, RFC-003

Builds on
---------
- RFC-003 (domain models)

Blocks
------
- RFC-005 (incident APIs) until auth is in place for protected endpoints.

Complexity: Medium-High

Acceptance Criteria
------------------
- Login creates session cookie with 30-minute expiry.
- Lockout enforced after 5 failed attempts; unlock after cooldown or admin reset.
- RBAC denies access with 403 for insufficient permissions.
- Password reset sends email (mocked in dev) and allows password change with token expiry.

API Contracts
-------------
- `POST /service/auth/login` request: { "username": "", "password": "" } response: { "session": true }
- `POST /service/auth/register` request: { "email":"", "password":"", "name":"" }
- `GET /service/auth/isloggedin` response: { "loggedIn": true, "user": { ... } }

Implementation Details
----------------------
- Use Spring Security with custom session management or a lightweight filter-based session store.
- Password hashing: PBKDF2 by default; strategy to migrate to Argon2 in RFC-016.
- Email: use Spring Mail with dev mock provider.
- Session cookie settings: `HttpOnly`, `Secure`, SameSite=Lax; 30-minute expiry.

Testing Strategy
----------------
- Unit tests for auth service logic and lockout.
- Integration tests with MockMvc for endpoints.

Implementation Prompt
---------------------
See `implementation-prompt-RFC-004.md`.
