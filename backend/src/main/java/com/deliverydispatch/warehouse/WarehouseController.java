package com.deliverydispatch.warehouse;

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
@RequestMapping("/api/v1/warehouse")
public class WarehouseController {

    private final WarehouseScanRepository scans;

    public WarehouseController(WarehouseScanRepository scans) {
        this.scans = scans;
    }

    @PostMapping("/scans")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','DISPATCHER','WAREHOUSE_STAFF')")
    ApiResponse<WarehouseScanView> scan(Authentication authentication, @Valid @RequestBody WarehouseScanRequest request) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        WarehouseScanEntity scan = new WarehouseScanEntity(
                UUID.randomUUID(),
                user.organizationId(),
                request
        );
        return ApiResponse.of(scans.save(scan).toView());
    }

    @GetMapping("/scans")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','DISPATCHER','WAREHOUSE_STAFF')")
    ApiResponse<List<WarehouseScanView>> listScans(Authentication authentication) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        return ApiResponse.of(scans.findByOrganizationIdOrderByScannedAtDesc(user.organizationId()).stream()
                .map(WarehouseScanEntity::toView)
                .toList());
    }
}
