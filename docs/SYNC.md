# Sync And Offline Model

## Goals

- Mobile users can work with weak or no network.
- Self-host deployments can run standalone.
- Optional cloud relay does not become the source of truth for self-host installs.

## Event Shape

Each offline event needs:

- `sourceDeviceId`
- `stream`
- `sequenceNumber`
- `idempotencyKey`
- `occurredAt`
- `payload`

## Conflict Rules

- Tracking, scan, proof, and payment events are append-only.
- Duplicate idempotency keys return the original accepted result.
- Server-owned state transitions must reject invalid workflow jumps.
- Self-host deployments can relay selected accepted events to cloud after local acceptance.

## Next Work

- Persist sync events instead of returning accepted IDs only.
- Add device registration and device trust.
- Add per-stream cursor pull APIs.
- Add replay window, dead-letter queue, and conflict response details.
