package com.deliverydispatch.notifications;

import com.deliverydispatch.providers.messaging.MessageChannel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification_templates")
public class NotificationTemplateEntity {
    @Id
    private UUID id;
    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;
    @Column(name = "template_key", nullable = false)
    private String templateKey;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageChannel channel;
    @Column(nullable = false)
    private String subject;
    @Column(nullable = false)
    private String body;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected NotificationTemplateEntity() {
    }

    public NotificationTemplateEntity(UUID id, UUID organizationId, NotificationTemplateRequest request) {
        this.id = id;
        this.organizationId = organizationId;
        this.templateKey = request.templateKey();
        this.channel = request.channel();
        this.subject = request.subject();
        this.body = request.body();
        this.createdAt = Instant.now();
    }

    public NotificationTemplateView toView() {
        return new NotificationTemplateView(id, templateKey, channel, subject, body);
    }
}
