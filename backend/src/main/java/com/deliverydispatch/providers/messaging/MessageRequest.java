package com.deliverydispatch.providers.messaging;

import java.util.Map;

public record MessageRequest(
        MessageChannel channel,
        String recipient,
        String templateKey,
        Map<String, String> variables
) {
}
