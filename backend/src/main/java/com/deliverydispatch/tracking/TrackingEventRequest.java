package com.deliverydispatch.tracking;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record TrackingEventRequest(
        UUID orderId,
        UUID actorId,
        @NotNull TrackingEventType eventType,
        @NotBlank String idempotencyKey,
        Double latitude,
        Double longitude,
        @NotNull Instant occurredAt,
        Map<String, Object> payload
) {
}
