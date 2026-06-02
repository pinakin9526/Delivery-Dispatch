package com.deliverydispatch.notifications;

import com.deliverydispatch.providers.messaging.MessageChannel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotificationTemplateRequest(
        @NotBlank String templateKey,
        @NotNull MessageChannel channel,
        @NotBlank String subject,
        @NotBlank String body
) {
}
