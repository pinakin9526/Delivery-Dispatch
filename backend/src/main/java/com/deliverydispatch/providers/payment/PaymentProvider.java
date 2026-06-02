package com.deliverydispatch.providers.payment;

import java.math.BigDecimal;

public interface PaymentProvider {

    PaymentIntent createPaymentIntent(String tenantId, BigDecimal amount, String currency, String reference);
}
