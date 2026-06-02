package com.deliverydispatch.dispatch;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.deliverydispatch.auth.CurrentUser;
import com.deliverydispatch.tenant.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DispatchService {

    private final OrderRepository orders;

    public DispatchService(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional
    public OrderSummary create(CurrentUser user, CreateOrderRequest request) {
        Instant now = Instant.now();
        OrderEntity order = new OrderEntity(
                UUID.randomUUID(),
                user == null ? TenantContext.demo().organizationId() : user.organizationId(),
                request.orderNumber(),
                OrderStatus.CREATED,
                request.customerName(),
                request.customerPhone(),
                request.pickupAddress(),
                request.deliveryAddress(),
                request.priority(),
                request.codAmount() == null ? BigDecimal.ZERO : request.codAmount(),
                now,
                now
        );
        return toSummary(orders.save(order));
    }

    public List<OrderSummary> list(CurrentUser user) {
        UUID organizationId = user == null ? TenantContext.demo().organizationId() : user.organizationId();
        return orders.findByOrganizationIdOrderByCreatedAtDesc(organizationId).stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional
    public OrderSummary transition(CurrentUser user, UUID orderId, OrderStatus status) {
        UUID organizationId = user == null ? TenantContext.demo().organizationId() : user.organizationId();
        OrderEntity existing = orders.findByIdAndOrganizationId(orderId, organizationId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        existing.transition(status);
        return toSummary(existing);
    }

    public OrderEntity getForOrganization(UUID orderId, UUID organizationId) {
        return orders.findByIdAndOrganizationId(orderId, organizationId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
    }

    public OrderSummary toSummary(OrderEntity order) {
        return new OrderSummary(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus(),
                order.getCustomerName(),
                order.getCustomerPhone(),
                order.getPickupAddress(),
                order.getDeliveryAddress(),
                order.getPickupLatitude(),
                order.getPickupLongitude(),
                order.getDeliveryLatitude(),
                order.getDeliveryLongitude(),
                order.getPriority(),
                order.getCodAmount(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
