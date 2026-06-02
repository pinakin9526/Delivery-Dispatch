package com.deliverydispatch.inventory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record InventoryItemRequest(
        @NotBlank String sku,
        @NotBlank String name,
        @NotBlank String warehouseCode,
        @PositiveOrZero int quantityOnHand,
        @PositiveOrZero int reorderThreshold
) {
}
