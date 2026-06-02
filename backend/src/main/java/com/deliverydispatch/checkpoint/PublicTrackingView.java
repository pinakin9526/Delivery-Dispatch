package com.deliverydispatch.checkpoint;

import com.deliverydispatch.dispatch.OrderStatus;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record PublicTrackingView(
        UUID orderId,
        String orderNumber,
        OrderStatus status,
        String customerName,
        String pickupAddress,
        String deliveryAddress,
        Double pickupLatitude,
        Double pickupLongitude,
        Double deliveryLatitude,
        Double deliveryLongitude,
        Set<CheckpointAction> allowedActions,
        Instant expiresAt
) {
}
