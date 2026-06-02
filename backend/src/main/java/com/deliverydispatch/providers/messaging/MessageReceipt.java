package com.deliverydispatch.providers.messaging;

public record MessageReceipt(
        String provider,
        String providerMessageId,
        String status
) {
}
