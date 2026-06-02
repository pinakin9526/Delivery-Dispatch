# Delivery Dispatch Complete Solution Plan

## Summary
Build a greenfield multi-platform logistics SaaS and self-hostable community edition with:

- Spring Boot modular monolith backend.
- React web master/admin/dispatch console.
- Flutter role-based mobile app for drivers, warehouse staff, dispatchers, managers, and customers.
- PostgreSQL + PostGIS as the primary database.
- Google Maps first for maps, geocoding, ETA, routing, and distance calculations, behind a provider abstraction.
- Realtime via backend events, WebSocket/SSE dashboards, mobile polling fallback, and Firebase/FCM reserved for push/mobile notification support.
- Hybrid deployment: hosted SaaS plus local/self-host “master system” with optional cloud relay sync.

## Core Architecture
- Use a modular monolith with clear bounded modules: tenant, identity, dispatch, tracking, warehouse, inventory, fleet, billing, notifications, integrations, analytics, and sync.
- Multi-tenancy model: organizations contain branches, warehouses, users, roles, customers, vehicles, drivers, pricing rules, and workflow configuration.
- Authentication: built-in Spring Security auth with RBAC, JWT/session support, plus Google and Apple sign-in. SSO/Keycloak can be added later through an identity-provider adapter.
- Deployment:
  - SaaS: Dockerized backend, React frontend, PostgreSQL/PostGIS, object storage, Redis-compatible cache/queue if needed.
  - Community/self-host: Docker Compose install, local network access, backup/restore tooling, optional cloud relay.
- Offline/sync:
  - Mobile and local host capture events offline.
  - Server receives append-only tracking, scan, proof, payment, and status events with idempotency keys.
  - Local host is source of truth for self-host installs; optional cloud relay syncs selected events, backups, tracking links, and notifications.

## Product Modules
- Master management web console:
  - Tenant setup, branches, warehouses, users, roles, customers, service areas, vehicles, drivers, pricing, workflows, integrations, and reports.
  - Dispatcher board with orders, route assignment, driver status, warehouse queues, map view, exceptions, and SLA alerts.
- Order and dispatch:
  - Create/import orders, assign pickup/delivery, support multi-stop routes, delivery windows, priority, COD, fragile/hazard flags, and returns.
  - Route planning uses Google Maps APIs first; optimization logic remains replaceable.
- Tracking:
  - Driver consent session tracking starts/stops per shift or delivery.
  - GPS events include driver, order/route, timestamp, accuracy, battery/network metadata when available.
  - Customer tracking page shows order status, map/ETA when allowed, checkpoint history, and proof status.
- No-app tracking:
  - Secure signed links and QR codes for checkpoint updates.
  - Link actions support pickup scan, hub/warehouse scan, out-for-delivery, failed attempt, delivered, return, OTP, photo, note, and signature.
  - Tokens are scoped, expiring, auditable, and can be sent by SMS, WhatsApp, email, or push.
- Warehouse:
  - Inbound receiving, bin/rack locations, package scans, sorting, bagging, manifesting, route loading, returns, damaged/lost handling, and cycle checks.
- Inventory and procurement:
  - Product/SKU catalog, stock locations, adjustments, transfer orders, purchase orders, supplier records, reorder thresholds, and stock reports.
- Fleet:
  - Vehicles, driver assignment, documents, fuel/expense logs, maintenance schedules, route history, and availability.
- Billing and finance:
  - Operational charges, COD tracking, invoices, settlements, delivery fee rules, taxes/discounts, customer statements, and payment reports.
  - SaaS subscription billing through payment-provider adapters, with Stripe/Razorpay-compatible implementations.
- Notifications:
  - Email, SMS, WhatsApp, and push notifications through provider adapters.
  - Templates are tenant-configurable for order creation, pickup, dispatch, failed delivery, OTP, delivery complete, invoices, and exceptions.
- Analytics:
  - Delivery performance, driver performance, warehouse throughput, failed attempts, SLA breaches, COD reconciliation, revenue, cost, inventory, and fleet reports.

## Public Interfaces And Data Contracts
- REST APIs for admin/master data, orders, warehouses, inventory, fleet, billing, reports, and integrations.
- Realtime APIs:
  - WebSocket/SSE channels for dispatcher dashboards, live route updates, order status changes, warehouse events, and alerts.
- Mobile sync APIs:
  - Pull assigned work by user/role.
  - Push offline event batches with idempotency keys.
  - Resolve server acknowledgements and conflict responses.
- Tracking-link APIs:
  - Signed token validation.
  - Public checkpoint submission.
  - Customer tracking read model.
- Integration APIs:
  - Public REST API keys per tenant.
  - Outbound webhooks for order created, assigned, picked up, scanned, out for delivery, failed, delivered, returned, invoice created, and payment updated.
- Storage:
  - Proof photos/signatures/documents stored in object storage or local filesystem adapter for self-host installs.

## Test Plan
- Unit tests for pricing, workflow rules, RBAC permissions, token validation, tracking event ingestion, sync idempotency, and billing calculations.
- Integration tests for tenant isolation, order lifecycle, warehouse scan lifecycle, route assignment, offline event replay, webhook delivery, and payment-provider adapters.
- E2E tests for React master console: order creation, dispatch board, warehouse scans, live tracking, billing, reports, and tenant configuration.
- Flutter tests for role-based navigation, offline queue, GPS session lifecycle, proof capture, sync recovery, and no-network behavior.
- Security tests for tenant boundary leaks, expired tracking links, replayed tokens, invalid OTPs, unauthorized role access, and webhook signing.
- Acceptance scenarios:
  - Local business creates an order, assigns a driver, tracks live delivery, captures OTP/photo/signature, and invoices the customer.
  - Warehouse receives, scans, sorts, loads, dispatches, returns, and reconciles packages.
  - Driver works offline, completes stops, reconnects, and syncs without duplicate status changes.
  - Self-host install runs locally, mobile app connects by QR/base URL, then syncs selected events to cloud relay when enabled.

## Assumptions
- First release is deep across all major modules, not just dispatch, so timeline should be treated as a full product build.
- One Flutter app will serve multiple roles instead of separate mobile apps.
- Google Maps is the first maps provider, but all map/routing calls go through an internal adapter.
- Payment, messaging, object storage, and identity integrations use provider adapters to support SaaS and self-host deployments.
- Community/self-host edition can run standalone; cloud relay is optional, not required.
