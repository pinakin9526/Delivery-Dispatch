# Continuation Checklist

## Already Implemented

- [x] Monorepo folders: `backend`, `web`, `mobile`, `infra`, `docs`.
- [x] Root README, `.gitignore`, `.editorconfig`.
- [x] Docker Compose for Postgres/PostGIS, Redis, MinIO, backend, and web.
- [x] Spring Boot project metadata and profile config.
- [x] Maven profiles and split Spring YAML files for `local`, `test`, `self-host`, and `saas`.
- [x] Flyway migration for tenant, branch, warehouse, user, order, tracking, sync, and checkpoint token foundations.
- [x] Backend API skeleton for system, tenant, orders, tracking, public checkpoints, sync, warehouse, inventory, fleet, billing, notifications, integrations, and analytics.
- [x] JPA persistence for orders, tracking, no-app checkpoint audits/tokens, sync events, warehouse scans, inventory items, fleet vehicles, invoices, notification templates, webhooks, tenants, branches, warehouses, and users.
- [x] Method-level role gates on major backend module actions.
- [x] Provider interfaces for maps, storage, payments, messaging, and cloud relay.
- [x] React operational console scaffold.
- [x] React console wired to backend APIs for order, status, tracking, checkpoint, sync, warehouse, billing, notification, webhook, analytics, system, and tenant flows.
- [x] Hybrid auth scaffold with password, Google test-login, Apple test-login, seeded local admin, bearer token auth, and role-aware web modules.
- [x] Signed no-app tracking/checkpoint link flow with public `/track/{token}` and `/checkpoint/{token}` web routes.
- [x] Map provider toggle scaffolding with OSM default and Google embed support when API key is configured.
- [x] Spring Boot serves the built React app from `backend/src/main/resources/static`.
- [x] Windows installer scaffold under `packaging/windows`.
- [x] Flutter role-based mobile shell.
- [x] Architecture, API, sync, security, deployment, and continuation docs.

## Highest-Value Next Tasks

- [ ] Add Maven wrapper or install Maven locally; run backend compile/tests with `mvn -Ptest test`.
- [ ] Replace test OAuth endpoints with real Google/Apple token validation.
- [ ] Expand tenant context into a request filter and remove remaining demo fallbacks.
- [ ] Add formal workflow transition rules for order status changes.
- [ ] Add stock adjustment, payment, settlement, webhook delivery, and notification log workflows.
- [ ] Wire Google Maps geocoding/routing adapter.
- [ ] Replace remaining demo web create actions with full CRUD forms, validation, and optimistic updates.
- [ ] Finish Windows installer payload bundling for Temurin Java and PostgreSQL/PostGIS.
- [ ] Add Flutter API client, offline queue storage, and sync replay.
- [ ] Add CI with backend, web, and mobile checks.

## Verification Notes

- Java 21, Node 22, npm 10, Flutter 3.41, and Dart 3.11 are available locally.
- Maven and Gradle were not installed globally during the first implementation pass.
- Backend Dockerfile uses a Maven builder image; local backend commands still need Maven or a wrapper.

## Product Decisions Locked

- Hybrid SaaS plus self-host/community deployment.
- Modular monolith backend.
- PostgreSQL/PostGIS database.
- Google Maps first, behind provider adapter.
- One Flutter app for all mobile roles.
- Email, SMS, WhatsApp, and push notification channels.
- Deep full-suite product direction, with dispatch/tracking as the core experience.
