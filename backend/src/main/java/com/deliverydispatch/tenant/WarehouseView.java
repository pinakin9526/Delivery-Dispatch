package com.deliverydispatch.tenant;

import java.util.UUID;

public record WarehouseView(UUID id, UUID branchId, String name, String code, String address) {
}
