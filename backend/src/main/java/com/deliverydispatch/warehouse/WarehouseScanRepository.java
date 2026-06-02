package com.deliverydispatch.warehouse;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WarehouseScanRepository extends JpaRepository<WarehouseScanEntity, UUID> {
    List<WarehouseScanEntity> findByOrganizationIdOrderByScannedAtDesc(UUID organizationId);
}
