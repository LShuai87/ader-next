## ADDED Requirements

### Requirement: Auth baseline APIs MUST use a unified response contract with traceability
The system SHALL use a unified success and failure response envelope for the Week 1 auth baseline APIs, including `/api/v1/auth/login`, `/api/v1/auth/me`, and `/api/v1/auth/menus`, and every response SHALL include or expose a stable `traceId`.

#### Scenario: Auth API returns a handled business or security error
- **WHEN** an unauthenticated, forbidden, or invalid request reaches a Week 1 auth baseline API
- **THEN** the system returns a stable error structure that includes a recognizable error code and a `traceId` for troubleshooting

### Requirement: Security-sensitive actions MUST leave minimum logs and audit evidence
The system SHALL record minimum observability evidence for login success, login failure, logout, permission-denied requests, and at least one auditable write or initialization action, without leaking secrets or raw sensitive payloads.

#### Scenario: Team inspects Week 1 smoke evidence
- **WHEN** the team reviews logs and audit outputs after executing the smoke checklist
- **THEN** they can trace authentication and permission-sensitive actions without exposing passwords, tokens, connection strings, or full internal stack traces
