package com.deliverydispatch.integrations;

import com.deliverydispatch.auth.CurrentUser;
import com.deliverydispatch.shared.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/integrations")
public class IntegrationController {

    private final WebhookSubscriptionRepository webhooks;

    public IntegrationController(WebhookSubscriptionRepository webhooks) {
        this.webhooks = webhooks;
    }

    @PostMapping("/webhooks")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN')")
    ApiResponse<WebhookSubscriptionView> create(Authentication authentication, @Valid @RequestBody WebhookSubscriptionRequest request) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        WebhookSubscriptionEntity webhook = new WebhookSubscriptionEntity(
                UUID.randomUUID(),
                user.organizationId(),
                request
        );
        return ApiResponse.of(webhooks.save(webhook).toView());
    }

    @GetMapping("/webhooks")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN')")
    ApiResponse<List<WebhookSubscriptionView>> list(Authentication authentication) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        return ApiResponse.of(webhooks.findByOrganizationIdOrderByCreatedAtDesc(user.organizationId()).stream()
                .map(WebhookSubscriptionEntity::toView)
                .toList());
    }
}
