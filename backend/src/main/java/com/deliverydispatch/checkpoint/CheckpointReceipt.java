package com.deliverydispatch.checkpoint;

import java.time.Instant;
import java.util.UUID;

public record CheckpointReceipt(
        UUID receiptId,
        CheckpointAction action,
        boolean accepted,
        Instant acceptedAt,
        String message
) {
}
