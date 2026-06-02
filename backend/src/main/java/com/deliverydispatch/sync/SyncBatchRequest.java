package com.deliverydispatch.sync;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SyncBatchRequest(
        @NotEmpty List<@Valid SyncEventRequest> events
) {
}
