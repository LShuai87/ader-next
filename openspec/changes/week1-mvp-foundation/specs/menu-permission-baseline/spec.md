## ADDED Requirements

### Requirement: System MUST expose a role-scoped permission snapshot
The system SHALL expose `/api/v1/auth/menus` as the canonical Week 1 permission snapshot endpoint and SHALL return role-scoped menus, page permission codes, action permission codes, field rules, and data scope placeholders in a stable structure.

#### Scenario: Client loads menus after authentication
- **WHEN** the authenticated client requests `/api/v1/auth/menus`
- **THEN** the response contains the menu tree and the permission snapshot required to build navigation, route guards, and action visibility

### Requirement: Frontend MUST enforce page and action permission differences
The Web application SHALL derive menu visibility, protected route access, and action-level visibility from the permission snapshot, and SHALL demonstrate at least one observable difference between admin and business roles during Week 1 smoke validation.

#### Scenario: Different roles enter the application shell
- **WHEN** an administrator and a business role user log into the system separately
- **THEN** they see different menus, page access results, or action visibility according to the permission snapshot
