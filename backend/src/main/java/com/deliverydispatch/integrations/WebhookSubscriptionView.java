package com.deliverydispatch.integrations;

import java.util.UUID;

public record WebhookSubscriptionView(
        UUID id,
        String eventType,
        String targetUrl,
        boolean signingEnabled,
        boolean active
) {
}
