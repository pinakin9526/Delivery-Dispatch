package com.deliverydispatch.billing;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record InvoiceView(
        UUID id,
        UUID orderId,
        String customerName,
        BigDecimal deliveryCharge,
        BigDecimal codAmount,
        String currency,
        String status,
        Instant createdAt
) {
}
