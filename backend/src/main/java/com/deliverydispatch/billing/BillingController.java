package com.deliverydispatch.billing;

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
@RequestMapping("/api/v1/billing")
public class BillingController {

    private final InvoiceRepository invoices;

    public BillingController(InvoiceRepository invoices) {
        this.invoices = invoices;
    }

    @PostMapping("/invoices")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','BILLING_MANAGER')")
    ApiResponse<InvoiceView> create(Authentication authentication, @Valid @RequestBody InvoiceRequest request) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        InvoiceEntity invoice = new InvoiceEntity(
                UUID.randomUUID(),
                user.organizationId(),
                request
        );
        return ApiResponse.of(invoices.save(invoice).toView());
    }

    @GetMapping("/invoices")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','BILLING_MANAGER')")
    ApiResponse<List<InvoiceView>> list(Authentication authentication) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        return ApiResponse.of(invoices.findByOrganizationIdOrderByCreatedAtDesc(user.organizationId()).stream()
                .map(InvoiceEntity::toView)
                .toList());
    }
}
