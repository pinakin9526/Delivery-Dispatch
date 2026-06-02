package com.deliverydispatch.notifications;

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
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationTemplateRepository templates;

    public NotificationController(NotificationTemplateRepository templates) {
        this.templates = templates;
    }

    @PostMapping("/templates")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN')")
    ApiResponse<NotificationTemplateView> create(Authentication authentication, @Valid @RequestBody NotificationTemplateRequest request) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        NotificationTemplateEntity template = new NotificationTemplateEntity(
                UUID.randomUUID(),
                user.organizationId(),
                request
        );
        return ApiResponse.of(templates.save(template).toView());
    }

    @GetMapping("/templates")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','DISPATCHER','SUPPORT_AGENT')")
    ApiResponse<List<NotificationTemplateView>> list(Authentication authentication) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        return ApiResponse.of(templates.findByOrganizationIdOrderByCreatedAtDesc(user.organizationId()).stream()
                .map(NotificationTemplateEntity::toView)
                .toList());
    }
}
