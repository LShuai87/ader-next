## ADDED Requirements

### Requirement: System MUST define environment baselines for Week 1
The system SHALL define development, test, and staging configuration baselines for both the Web and API applications, including environment variable examples, configuration ownership, and secrets handling boundaries.

#### Scenario: Team prepares non-production environments
- **WHEN** the team provisions local development, shared testing, or staging environments
- **THEN** each environment has a documented configuration baseline and sensitive values remain outside version control

### Requirement: API MUST manage migrations and seed data as versioned assets
The API application SHALL manage database schema migration files and Week 1 seed data as versioned artifacts, including at least the auth baseline, menu resources, role bindings, and demonstration accounts required for smoke validation.

#### Scenario: Database is initialized for Week 1 smoke testing
- **WHEN** the API migration pipeline runs on an empty database
- **THEN** the schema and minimum Week 1 initialization data are created in a repeatable, versioned manner
