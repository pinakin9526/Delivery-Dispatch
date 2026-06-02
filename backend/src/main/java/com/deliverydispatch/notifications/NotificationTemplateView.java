package com.deliverydispatch.notifications;

import com.deliverydispatch.providers.messaging.MessageChannel;

import java.util.UUID;

public record NotificationTemplateView(
        UUID id,
        String templateKey,
        MessageChannel channel,
        String subject,
        String body
) {
}
