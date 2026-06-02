package com.deliverydispatch.providers.payment;

import java.math.BigDecimal;

public record PaymentIntent(
        String provider,
        String providerReference,
        BigDecimal amount,
        String currency,
        String status
) {
}
