package com.deliverydispatch.dispatch;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderSummary(
        UUID id,
        String orderNumber,
        OrderStatus status,
        String customerName,
        String customerPhone,
        String pickupAddress,
        String deliveryAddress,
        Double pickupLatitude,
        Double pickupLongitude,
        Double deliveryLatitude,
        Double deliveryLongitude,
        OrderPriority priority,
        BigDecimal codAmount,
        Instant createdAt,
        Instant updatedAt
) {
}
