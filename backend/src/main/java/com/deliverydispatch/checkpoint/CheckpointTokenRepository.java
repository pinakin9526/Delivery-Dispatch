package com.deliverydispatch.checkpoint;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CheckpointTokenRepository extends JpaRepository<CheckpointTokenEntity, UUID> {

    Optional<CheckpointTokenEntity> findByTokenHash(String tokenHash);
}
