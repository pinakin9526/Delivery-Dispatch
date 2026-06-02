package com.deliverydispatch.sync;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SyncEventRepository extends JpaRepository<SyncEventEntity, UUID> {
    Optional<SyncEventEntity> findByOrganizationIdAndSourceDeviceIdAndStreamAndSequenceNumber(
            UUID organizationId,
            String sourceDeviceId,
            String stream,
            Long sequenceNumber
    );
}
