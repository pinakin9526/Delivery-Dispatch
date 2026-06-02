package com.deliverydispatch.integrations;

import jakarta.validation.constraints.NotBlank;

public record WebhookSubscriptionRequest(
        @NotBlank String eventType,
        @NotBlank String targetUrl,
        String signingSecret
) {
}
