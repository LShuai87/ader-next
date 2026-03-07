## ADDED Requirements

### Requirement: System MUST provide the Week 1 authentication session loop
The system SHALL support username-password login, logout, current-user loading, and session invalidation for `Week 1`, and SHALL use a Bearer access token with server-side session registration to track active login context.

#### Scenario: User completes the normal login flow
- **WHEN** a valid user submits correct credentials
- **THEN** the system authenticates the user, registers the session, returns an access token, and makes the current user context available through `/api/v1/auth/me`

#### Scenario: User logs out or session becomes invalid
- **WHEN** the user logs out or the access token is no longer valid
- **THEN** the system invalidates the session and the client is forced back to the login entrypoint

### Requirement: Client MUST recover and guard authentication state consistently
The Web application SHALL restore authentication state on application boot, SHALL request `/api/v1/auth/me` before entering protected areas, and SHALL handle `401` and `403` responses through a consistent route-guard and session-reset flow.

#### Scenario: User refreshes a protected page after login
- **WHEN** the browser reloads while the user is on a protected route
- **THEN** the client reloads current-user state before rendering the protected shell or redirects to login if the session is invalid
