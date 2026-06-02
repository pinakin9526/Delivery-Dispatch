package com.deliverydispatch.tenant;

import java.util.UUID;

public record TenantContext(UUID organizationId, UUID branchId, UUID warehouseId) {

    public static TenantContext demo() {
        return new TenantContext(
                UUID.fromString("00000000-0000-0000-0000-000000000001"),
                UUID.fromString("00000000-0000-0000-0000-000000000101"),
                UUID.fromString("00000000-0000-0000-0000-000000000201")
        );
    }
}
