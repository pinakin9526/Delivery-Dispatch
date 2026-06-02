package com.deliverydispatch.billing;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

public record InvoiceRequest(
        UUID orderId,
        @NotBlank String customerName,
        @PositiveOrZero BigDecimal deliveryCharge,
        @PositiveOrZero BigDecimal codAmount,
        @NotBlank String currency
) {
}
