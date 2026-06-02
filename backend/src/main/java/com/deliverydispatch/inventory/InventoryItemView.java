package com.deliverydispatch.inventory;

import java.util.UUID;

public record InventoryItemView(
        UUID id,
        String sku,
        String name,
        String warehouseCode,
        int quantityOnHand,
        int reorderThreshold
) {
}
