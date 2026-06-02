package com.deliverydispatch.billing;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<InvoiceEntity, UUID> {
    List<InvoiceEntity> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
}
