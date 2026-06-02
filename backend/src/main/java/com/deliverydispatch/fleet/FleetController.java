package com.deliverydispatch.fleet;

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
@RequestMapping("/api/v1/fleet")
public class FleetController {

    private final VehicleRepository vehicles;

    public FleetController(VehicleRepository vehicles) {
        this.vehicles = vehicles;
    }

    @PostMapping("/vehicles")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','FLEET_MANAGER')")
    ApiResponse<VehicleView> create(Authentication authentication, @Valid @RequestBody VehicleRequest request) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        VehicleEntity vehicle = new VehicleEntity(
                UUID.randomUUID(),
                user.organizationId(),
                request
        );
        return ApiResponse.of(vehicles.save(vehicle).toView());
    }

    @GetMapping("/vehicles")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','FLEET_MANAGER','DISPATCHER')")
    ApiResponse<List<VehicleView>> list(Authentication authentication) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        return ApiResponse.of(vehicles.findByOrganizationIdOrderByCreatedAtDesc(user.organizationId()).stream()
                .map(VehicleEntity::toView)
                .toList());
    }
}
