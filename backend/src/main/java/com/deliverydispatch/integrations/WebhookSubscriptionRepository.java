package com.deliverydispatch.integrations;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WebhookSubscriptionRepository extends JpaRepository<WebhookSubscriptionEntity, UUID> {
    List<WebhookSubscriptionEntity> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
}
