package com.deliverydispatch.warehouse;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record WarehouseScanRequest(
        UUID orderId,
        @NotBlank String packageCode,
        @NotBlank String action,
        String binCode,
        String note
) {
}
