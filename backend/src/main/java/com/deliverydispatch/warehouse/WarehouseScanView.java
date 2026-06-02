package com.deliverydispatch.warehouse;

import java.time.Instant;
import java.util.UUID;

public record WarehouseScanView(
        UUID id,
        UUID orderId,
        String packageCode,
        String action,
        String binCode,
        String note,
        Instant scannedAt
) {
}
