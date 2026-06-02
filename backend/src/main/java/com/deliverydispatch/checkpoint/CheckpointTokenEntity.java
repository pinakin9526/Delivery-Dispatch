package com.deliverydispatch.checkpoint;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "checkpoint_tokens")
public class CheckpointTokenEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "order_id")
    private UUID orderId;

    @Column(name = "token_hash", nullable = false)
    private String tokenHash;

    @Column(nullable = false)
    private String scope;

    @Column(nullable = false)
    private String token;

    @Column(name = "allowed_actions")
    private String allowedActions;

    @Enumerated(EnumType.STRING)
    @Column(name = "replay_policy", nullable = false)
    private CheckpointReplayPolicy replayPolicy;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "consumed_at")
    private Instant consumedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "created_by")
    private UUID createdBy;

    protected CheckpointTokenEntity() {
    }

    public CheckpointTokenEntity(UUID id, UUID organizationId, UUID orderId, String tokenHash, String token, String scope,
                                 Set<CheckpointAction> allowedActions, CheckpointReplayPolicy replayPolicy,
                                 Instant expiresAt, UUID createdBy) {
        this.id = id;
        this.organizationId = organizationId;
        this.orderId = orderId;
        this.tokenHash = tokenHash;
        this.token = token;
        this.scope = scope;
        this.allowedActions = allowedActions.stream().map(Enum::name).collect(Collectors.joining(","));
        this.replayPolicy = replayPolicy;
        this.expiresAt = expiresAt;
        this.createdAt = Instant.now();
        this.createdBy = createdBy;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public String getToken() {
        return token;
    }

    public String getScope() {
        return scope;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getConsumedAt() {
        return consumedAt;
    }

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    public boolean isConsumed() {
        return consumedAt != null;
    }

    public boolean allows(CheckpointAction action) {
        return Arrays.stream(allowedActions.split(",")).anyMatch(value -> value.equals(action.name()));
    }

    public void consume() {
        if (replayPolicy == CheckpointReplayPolicy.CONSUME_ON_FIRST_SUCCESS) {
            this.consumedAt = Instant.now();
        }
    }
}
