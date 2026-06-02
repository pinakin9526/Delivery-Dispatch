package com.deliverydispatch.dispatch;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateOrderRequest(
        @NotBlank String orderNumber,
        @NotBlank String customerName,
        String customerPhone,
        @NotBlank String pickupAddress,
        @NotBlank String deliveryAddress,
        @NotNull OrderPriority priority,
        Instant deliveryWindowStart,
        Instant deliveryWindowEnd,
        @PositiveOrZero BigDecimal codAmount
) {
}
