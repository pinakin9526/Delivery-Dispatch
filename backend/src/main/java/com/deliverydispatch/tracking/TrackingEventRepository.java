package com.deliverydispatch.tracking;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrackingEventRepository extends JpaRepository<TrackingEventEntity, UUID> {

    Optional<TrackingEventEntity> findByOrganizationIdAndIdempotencyKey(UUID organizationId, String idempotencyKey);

    List<TrackingEventEntity> findByOrganizationIdAndOrderIdOrderByOccurredAt(UUID organizationId, UUID orderId);

    List<TrackingEventEntity> findByOrganizationIdOrderByOccurredAt(UUID organizationId);
}
