package com.deliverydispatch.inventory;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory_items")
public class InventoryItemEntity {
    @Id
    private UUID id;
    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;
    @Column(nullable = false)
    private String sku;
    @Column(nullable = false)
    private String name;
    @Column(name = "warehouse_code", nullable = false)
    private String warehouseCode;
    @Column(name = "quantity_on_hand", nullable = false)
    private int quantityOnHand;
    @Column(name = "reorder_threshold", nullable = false)
    private int reorderThreshold;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected InventoryItemEntity() {
    }

    public InventoryItemEntity(UUID id, UUID organizationId, InventoryItemRequest request) {
        this.id = id;
        this.organizationId = organizationId;
        this.sku = request.sku();
        this.name = request.name();
        this.warehouseCode = request.warehouseCode();
        this.quantityOnHand = request.quantityOnHand();
        this.reorderThreshold = request.reorderThreshold();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public InventoryItemView toView() {
        return new InventoryItemView(id, sku, name, warehouseCode, quantityOnHand, reorderThreshold);
    }
}
