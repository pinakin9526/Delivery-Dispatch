package com.deliverydispatch.tracking;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "tracking_events")
public class TrackingEventEntity {

    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "order_id")
    private UUID orderId;

    @Column(name = "actor_id")
    private UUID actorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private TrackingEventType eventType;

    @Column(name = "idempotency_key", nullable = false)
    private String idempotencyKey;

    private Double latitude;

    private Double longitude;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> payload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected TrackingEventEntity() {
    }

    public TrackingEventEntity(UUID id, UUID organizationId, UUID orderId, UUID actorId, TrackingEventType eventType,
                               String idempotencyKey, Double latitude, Double longitude, Instant occurredAt,
                               Map<String, Object> payload) {
        this.id = id;
        this.organizationId = organizationId;
        this.orderId = orderId;
        this.actorId = actorId;
        this.eventType = eventType;
        this.idempotencyKey = idempotencyKey;
        this.latitude = latitude;
        this.longitude = longitude;
        this.occurredAt = occurredAt;
        this.payload = payload;
        this.createdAt = Instant.now();
    }

    public TrackingEventView toView() {
        return new TrackingEventView(id, orderId, actorId, eventType, idempotencyKey, latitude, longitude, occurredAt, payload);
    }
}
