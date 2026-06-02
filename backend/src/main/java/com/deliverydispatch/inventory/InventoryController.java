package com.deliverydispatch.inventory;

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
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryItemRepository items;

    public InventoryController(InventoryItemRepository items) {
        this.items = items;
    }

    @PostMapping("/items")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','WAREHOUSE_STAFF')")
    ApiResponse<InventoryItemView> create(Authentication authentication, @Valid @RequestBody InventoryItemRequest request) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        InventoryItemEntity item = new InventoryItemEntity(
                UUID.randomUUID(),
                user.organizationId(),
                request
        );
        return ApiResponse.of(items.save(item).toView());
    }

    @GetMapping("/items")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','WAREHOUSE_STAFF','DISPATCHER')")
    ApiResponse<List<InventoryItemView>> list(Authentication authentication) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        return ApiResponse.of(items.findByOrganizationIdOrderByCreatedAtDesc(user.organizationId()).stream()
                .map(InventoryItemEntity::toView)
                .toList());
    }
}
