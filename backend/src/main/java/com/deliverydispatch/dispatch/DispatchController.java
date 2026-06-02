package com.deliverydispatch.dispatch;

import com.deliverydispatch.shared.api.ApiResponse;
import com.deliverydispatch.auth.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class DispatchController {

    private final DispatchService dispatchService;

    public DispatchController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','DISPATCHER')")
    ApiResponse<OrderSummary> create(Authentication authentication, @Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.of(dispatchService.create((CurrentUser) authentication.getPrincipal(), request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','DISPATCHER','WAREHOUSE_STAFF','FLEET_MANAGER','BILLING_MANAGER','SUPPORT_AGENT')")
    ApiResponse<List<OrderSummary>> list(Authentication authentication) {
        return ApiResponse.of(dispatchService.list((CurrentUser) authentication.getPrincipal()));
    }

    @PatchMapping("/{orderId}/status/{status}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','DISPATCHER','WAREHOUSE_STAFF','DRIVER')")
    ApiResponse<OrderSummary> updateStatus(Authentication authentication, @PathVariable UUID orderId, @PathVariable OrderStatus status) {
        return ApiResponse.of(dispatchService.transition((CurrentUser) authentication.getPrincipal(), orderId, status));
    }
}
