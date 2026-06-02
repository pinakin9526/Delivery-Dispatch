package com.deliverydispatch.warehouse;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "warehouse_scans")
public class WarehouseScanEntity {
    @Id
    private UUID id;
    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;
    @Column(name = "order_id")
    private UUID orderId;
    @Column(name = "package_code", nullable = false)
    private String packageCode;
    @Column(nullable = false)
    private String action;
    @Column(name = "bin_code")
    private String binCode;
    private String note;
    @Column(name = "scanned_at", nullable = false)
    private Instant scannedAt;

    protected WarehouseScanEntity() {
    }

    public WarehouseScanEntity(UUID id, UUID organizationId, WarehouseScanRequest request) {
        this.id = id;
        this.organizationId = organizationId;
        this.orderId = request.orderId();
        this.packageCode = request.packageCode();
        this.action = request.action();
        this.binCode = request.binCode();
        this.note = request.note();
        this.scannedAt = Instant.now();
    }

    public WarehouseScanView toView() {
        return new WarehouseScanView(id, orderId, packageCode, action, binCode, note, scannedAt);
    }
}
