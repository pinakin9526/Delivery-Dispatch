package com.deliverydispatch.tenant;

import java.util.UUID;

public record OrganizationSummary(
        UUID id,
        String name,
        String slug,
        String timezone,
        String currency,
        String deploymentMode
) {
}
