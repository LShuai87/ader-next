## ADDED Requirements

### Requirement: Web MUST provide the Week 1 shell experience
The Web application SHALL provide a minimal Week 1 shell including a login page, post-login home page, menu layout, tab container, and reusable list-page container so the team can validate authentication and navigation flows before business modules are implemented.

#### Scenario: User enters the application after successful login
- **WHEN** the user logs in successfully
- **THEN** the application renders the authenticated shell with navigable menus and a usable home entrypoint

### Requirement: Web MUST include placeholder pages for permission verification
The Web application SHALL include at least the placeholder or initial routes needed to verify the Week 1 permission anchors, including `dashboard.home.page`, `system.role.page`, `sales.order.page`, `inventory.txn.page`, and `inventory.balance.page`.

#### Scenario: Tester executes the Week 1 permission smoke path
- **WHEN** a tester signs in with the predefined Week 1 roles
- **THEN** the tester can verify route-level and action-level permission differences using the placeholder or initial pages without depending on full business CRUD completion
