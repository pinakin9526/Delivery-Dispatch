package com.deliverydispatch.checkpoint;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record TrackingLinkView(
        UUID id,
        UUID orderId,
        String token,
        String trackingUrl,
        String checkpointUrl,
        Set<CheckpointAction> allowedActions,
        Instant expiresAt
) {
}
