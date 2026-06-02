package com.deliverydispatch.tenant;

import java.util.UUID;

public record BranchView(UUID id, String name, String code, String address) {
}
