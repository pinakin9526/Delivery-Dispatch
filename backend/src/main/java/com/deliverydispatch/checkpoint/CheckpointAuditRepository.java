package com.deliverydispatch.checkpoint;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CheckpointAuditRepository extends JpaRepository<CheckpointAuditEntity, UUID> {
}
