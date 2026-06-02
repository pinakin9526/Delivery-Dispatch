package com.deliverydispatch.checkpoint;

import jakarta.validation.constraints.Positive;

import java.util.Set;

public record CreateTrackingLinkRequest(
        Set<CheckpointAction> allowedActions,
        CheckpointReplayPolicy replayPolicy,
        @Positive Long ttlMinutes
) {
}
