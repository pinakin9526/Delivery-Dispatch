# API Contracts

Base path: `/api/v1`.

## Implemented Skeleton Endpoints

- `GET /api/v1/system` - service metadata, active profile, module list.
- `GET /api/v1/tenants/current` - current tenant summary.
- `POST /api/v1/orders` - create a dispatch order.
- `GET /api/v1/orders` - list persisted tenant orders.
- `PATCH /api/v1/orders/{orderId}/status/{status}` - transition an order.
- `POST /api/v1/orders/{orderId}/tracking-links` - generate a signed public tracking/checkpoint link.
- `POST /api/v1/tracking/events` - append an idempotent tracking event.
- `GET /api/v1/tracking/events?orderId={id}` - list tracking events.
- `GET /api/v1/public/tracking/{token}` - load public customer tracking view.
- `POST /api/v1/public/checkpoints/{token}` - submit a signed-link/QR checkpoint.
- `POST /api/v1/sync/events` - push offline mobile/self-host event batches.
- `POST /api/v1/warehouse/scans` - capture receive/bin/sort/load/return scans.
- `GET /api/v1/warehouse/scans` - list captured warehouse scans.
- `POST /api/v1/inventory/items` - create an inventory item/SKU snapshot.
- `GET /api/v1/inventory/items` - list inventory items.
- `POST /api/v1/fleet/vehicles` - register a vehicle.
- `GET /api/v1/fleet/vehicles` - list vehicles.
- `POST /api/v1/billing/invoices` - create a draft operational invoice.
- `GET /api/v1/billing/invoices` - list invoices.
- `POST /api/v1/notifications/templates` - create a notification template.
- `GET /api/v1/notifications/templates` - list notification templates.
- `POST /api/v1/integrations/webhooks` - create a webhook subscription.
- `GET /api/v1/integrations/webhooks` - list webhook subscriptions.
- `GET /api/v1/analytics/summary` - operational analytics summary.
- `POST /api/v1/auth/login` - password login.
- `POST /api/v1/auth/oauth/google` - Google test OAuth login mapping.
- `POST /api/v1/auth/oauth/apple` - Apple test OAuth login mapping.
- `GET /api/v1/auth/me` - current authenticated user.
- `GET /api/v1/maps/config` - map provider config.
- `PUT /api/v1/system/public-access` - update public base URL and map provider.

## Required Next Contracts

- Auth:
  - `POST /api/v1/auth/login`
  - `POST /api/v1/auth/logout`
  - `GET /api/v1/auth/me`
  - `POST /api/v1/auth/oauth/google`
  - `POST /api/v1/auth/oauth/apple`
- Master data:
  - `organizations`, `branches`, `warehouses`, `users`, `roles`, `customers`, `vehicles`.
- Warehouse:
  - `POST /warehouse/manifests`
  - `POST /warehouse/loads`
  - `POST /warehouse/returns`
- Billing:
  - `POST /billing/payments`
  - `POST /billing/settlements`
  - `POST /billing/subscriptions`
- Integrations:
  - `POST /integrations/api-keys`
  - `POST /integrations/webhooks/test`

## Common Rules

- Every tenant-scoped request must carry organization context from auth claims or `X-Organization-Id` in early local/dev flows.
- Mutating mobile/offline requests must include idempotency keys.
- Public checkpoint requests must validate signed token scope, expiry, replay state, and audit metadata.
- Webhooks must be signed and retried with backoff.
