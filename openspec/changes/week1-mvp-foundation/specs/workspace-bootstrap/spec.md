## ADDED Requirements

### Requirement: Repository MUST provide the Week 1 application skeleton
The repository SHALL define a single-repo engineering skeleton for `Week 1` with `apps/web` and `apps/api` as the primary application boundaries, and SHALL keep `infra`, `scripts`, `docs`, and `openspec` as supporting directories for environment, automation, and specifications.

#### Scenario: Initialize repository structure for Phase 0
- **WHEN** the team starts `Week 1` implementation
- **THEN** the repository contains explicit top-level locations for web app, API app, infra templates, startup scripts, docs, and OpenSpec artifacts

### Requirement: Applications MUST expose minimal bootstrap entrypoints
The system SHALL provide minimal bootstrap entrypoints for the Web and API applications, including dependency installation guidance, local start commands, and configuration loading entrypoints, so developers can begin implementation without redefining project layout.

#### Scenario: Developer prepares a fresh local workspace
- **WHEN** a developer follows the bootstrap entrypoint guidance in a fresh checkout
- **THEN** the developer can identify where to place Web code, API code, shared scripts, and startup configuration without additional repository restructuring
