package com.deliverydispatch.integrations;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "webhook_subscriptions")
public class WebhookSubscriptionEntity {
    @Id
    private UUID id;
    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;
    @Column(name = "event_type", nullable = false)
    private String eventType;
    @Column(name = "target_url", nullable = false)
    private String targetUrl;
    @Column(name = "signing_secret")
    private String signingSecret;
    @Column(name = "signing_enabled", nullable = false)
    private boolean signingEnabled;
    @Column(nullable = false)
    private boolean active;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected WebhookSubscriptionEntity() {
    }

    public WebhookSubscriptionEntity(UUID id, UUID organizationId, WebhookSubscriptionRequest request) {
        this.id = id;
        this.organizationId = organizationId;
        this.eventType = request.eventType();
        this.targetUrl = request.targetUrl();
        this.signingSecret = request.signingSecret();
        this.signingEnabled = request.signingSecret() != null && !request.signingSecret().isBlank();
        this.active = true;
        this.createdAt = Instant.now();
    }

    public WebhookSubscriptionView toView() {
        return new WebhookSubscriptionView(id, eventType, targetUrl, signingEnabled, active);
    }
}
