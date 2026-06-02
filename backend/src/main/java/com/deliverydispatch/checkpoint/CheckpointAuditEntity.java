package com.deliverydispatch.checkpoint;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "checkpoint_audits")
public class CheckpointAuditEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "order_id")
    private UUID orderId;

    @Column(name = "checkpoint_token_id")
    private UUID checkpointTokenId;

    @Column(nullable = false)
    private String action;

    private String otp;

    private String note;

    private Double latitude;

    private Double longitude;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> proof;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "remote_address")
    private String remoteAddress;

    @Column(nullable = false)
    private boolean accepted;

    private String message;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected CheckpointAuditEntity() {
    }

    public CheckpointAuditEntity(UUID id, UUID organizationId, UUID orderId, UUID checkpointTokenId,
                                 CheckpointSubmissionRequest request, String userAgent, String remoteAddress,
                                 boolean accepted, String message) {
        this.id = id;
        this.organizationId = organizationId;
        this.orderId = orderId;
        this.checkpointTokenId = checkpointTokenId;
        this.action = request.action().name();
        this.otp = request.otp();
        this.note = request.note();
        this.latitude = request.latitude();
        this.longitude = request.longitude();
        this.proof = request.proof() == null ? Map.of() : request.proof();
        this.userAgent = userAgent;
        this.remoteAddress = remoteAddress;
        this.accepted = accepted;
        this.message = message;
        this.createdAt = Instant.now();
    }
}
