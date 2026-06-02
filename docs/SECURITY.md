# Security

## Baseline

- Built-in authentication with password login and JWT/session support.
- Google and Apple sign-in as additional identity providers.
- RBAC scoped by organization, branch, and warehouse.
- Tenant isolation must be enforced in every repository query.

## Public Links

No-app checkpoint links must be:

- Signed.
- Scoped to one order/action set.
- Expiring.
- Replay-protected when configured.
- Audited with user agent, IP, timestamp, and optional location.

## Sensitive Data

- Proof photos, signatures, invoices, and documents must use signed URLs.
- API keys and provider secrets stay in environment/config vaults.
- Webhook payloads must be signed.
- Customer tracking pages must reveal only tenant-approved fields.

## Current Dev Scaffold

The initial backend permits API calls to speed local iteration. Replace this with JWT/OAuth/RBAC enforcement before any production deployment.
