package com.deliverydispatch.tracking;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record TrackingEventView(
        UUID id,
        UUID orderId,
        UUID actorId,
        TrackingEventType eventType,
        String idempotencyKey,
        Double latitude,
        Double longitude,
        Instant occurredAt,
        Map<String, Object> payload
) {
}
