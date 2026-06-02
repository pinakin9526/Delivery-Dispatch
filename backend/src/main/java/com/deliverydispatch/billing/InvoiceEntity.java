package com.deliverydispatch.billing;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "invoices")
public class InvoiceEntity {
    @Id
    private UUID id;
    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;
    @Column(name = "order_id")
    private UUID orderId;
    @Column(name = "customer_name", nullable = false)
    private String customerName;
    @Column(name = "delivery_charge", nullable = false, precision = 12, scale = 2)
    private BigDecimal deliveryCharge;
    @Column(name = "cod_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal codAmount;
    @Column(nullable = false, length = 3)
    private String currency;
    @Column(nullable = false)
    private String status;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected InvoiceEntity() {
    }

    public InvoiceEntity(UUID id, UUID organizationId, InvoiceRequest request) {
        this.id = id;
        this.organizationId = organizationId;
        this.orderId = request.orderId();
        this.customerName = request.customerName();
        this.deliveryCharge = request.deliveryCharge() == null ? BigDecimal.ZERO : request.deliveryCharge();
        this.codAmount = request.codAmount() == null ? BigDecimal.ZERO : request.codAmount();
        this.currency = request.currency();
        this.status = "DRAFT";
        this.createdAt = Instant.now();
    }

    public InvoiceView toView() {
        return new InvoiceView(id, orderId, customerName, deliveryCharge, codAmount, currency, status, createdAt);
    }
}
