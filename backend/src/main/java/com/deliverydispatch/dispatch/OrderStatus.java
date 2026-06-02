package com.deliverydispatch.dispatch;

public enum OrderStatus {
    DRAFT,
    CREATED,
    PICKUP_ASSIGNED,
    PICKED_UP,
    WAREHOUSE_RECEIVED,
    SORTED,
    LOADED,
    OUT_FOR_DELIVERY,
    FAILED_ATTEMPT,
    DELIVERED,
    RETURNED,
    CANCELLED
}
