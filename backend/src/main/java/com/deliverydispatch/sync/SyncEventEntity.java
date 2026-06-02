package com.deliverydispatch.sync;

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
@Table(name = "sync_events")
public class SyncEventEntity {
    @Id
    private UUID id;
    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;
    @Column(name = "source_device_id", nullable = false)
    private String sourceDeviceId;
    @Column(nullable = false)
    private String stream;
    @Column(name = "sequence_number", nullable = false)
    private Long sequenceNumber;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> payload;
    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    protected SyncEventEntity() {
    }

    public SyncEventEntity(UUID id, UUID organizationId, SyncEventRequest request) {
        this.id = id;
        this.organizationId = organizationId;
        this.sourceDeviceId = request.sourceDeviceId();
        this.stream = request.stream();
        this.sequenceNumber = request.sequenceNumber();
        this.payload = request.payload();
        this.receivedAt = Instant.now();
    }
}
