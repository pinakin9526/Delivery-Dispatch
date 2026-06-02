# Architecture

## Shape

Delivery Dispatch is a modular monolith first. The first deployable is one Spring Boot service with package-level module boundaries and provider interfaces. This keeps SaaS and self-host deployments simple while preserving the ability to extract services later.

## Backend Modules

- `identity` - built-in auth, Google/Apple sign-in, RBAC, API keys.
- `tenant` - organizations, branches, warehouses, tenant settings, branding.
- `dispatch` - orders, route assignment, delivery lifecycle.
- `tracking` - consent GPS sessions, append-only events, customer read model.
- `checkpoint` - signed links and QR/no-app updates.
- `warehouse` - receive, scan, sort, bag, load, return, exception handling.
- `inventory` - SKUs, stock locations, purchase orders, transfers.
- `fleet` - vehicles, driver assignment, documents, maintenance.
- `billing` - COD, charges, invoices, settlements, SaaS subscriptions.
- `notifications` - email, SMS, WhatsApp, push templates and delivery.
- `integrations` - REST API keys, webhooks, external connectors.
- `analytics` - operational reports and SaaS admin reporting.
- `sync` - offline event ingestion and optional cloud relay.

## Data

PostgreSQL with PostGIS is the canonical database. Core mutable business state lives in normal relational tables. Tracking, sync, proof, scan, payment, and status changes are captured as append-only events with idempotency keys.

## Realtime

Dashboards use WebSocket/SSE channels backed by backend events. Mobile clients use realtime when available and polling/offline queue replay when the network is weak.

## Provider Adapters

External dependencies must be behind interfaces:

- Maps: Google Maps first.
- Messaging: email, SMS, WhatsApp, push/FCM.
- Payments: Stripe/Razorpay-style providers.
- Storage: object storage for SaaS, local filesystem for self-host.
- Cloud relay: optional event relay for self-host deployments.

## Frontend

The React console is an operational SaaS UI. It should favor dense tables, dashboards, queues, maps, and predictable workflows over marketing-style layout.

The Flutter app is role-based. One installed app serves drivers, warehouse staff, dispatchers, managers, and customers.
