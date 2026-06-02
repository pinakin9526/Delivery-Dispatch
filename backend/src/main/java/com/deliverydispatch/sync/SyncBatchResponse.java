package com.deliverydispatch.sync;

import java.time.Instant;
import java.util.List;

public record SyncBatchResponse(
        List<String> accepted,
        List<String> duplicates,
        List<String> conflicts,
        Instant serverTime
) {
}
