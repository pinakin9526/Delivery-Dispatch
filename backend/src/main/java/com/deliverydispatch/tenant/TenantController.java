package com.deliverydispatch.tenant;

import com.deliverydispatch.auth.AppUserRepository;
import com.deliverydispatch.auth.CurrentUser;
import com.deliverydispatch.shared.api.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping({"/api/v1/tenants", "/api/v1/tenant"})
public class TenantController {

    private final OrganizationRepository organizations;
    private final BranchRepository branches;
    private final WarehouseRepository warehouses;
    private final AppUserRepository users;

    public TenantController(OrganizationRepository organizations, BranchRepository branches,
                            WarehouseRepository warehouses, AppUserRepository users) {
        this.organizations = organizations;
        this.branches = branches;
        this.warehouses = warehouses;
        this.users = users;
    }

    @GetMapping("/current")
    public ApiResponse<OrganizationSummary> current(Authentication authentication) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        UUID organizationId = user == null ? TenantContext.demo().organizationId() : user.organizationId();
        return ApiResponse.of(organizations.findById(organizationId)
                .map(OrganizationEntity::toSummary)
                .orElse(new OrganizationSummary(organizationId, "Demo Local Logistics", "demo-local-logistics",
                        "Asia/Calcutta", "INR", "local")));
    }

    @GetMapping("/branches")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','DISPATCHER','WAREHOUSE_STAFF')")
    public ApiResponse<List<BranchView>> listBranches(Authentication authentication) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        return ApiResponse.of(branches.findByOrganizationIdOrderByName(user.organizationId()).stream()
                .map(BranchEntity::toView)
                .toList());
    }

    @GetMapping("/warehouses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','DISPATCHER','WAREHOUSE_STAFF')")
    public ApiResponse<List<WarehouseView>> listWarehouses(Authentication authentication) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        return ApiResponse.of(warehouses.findByOrganizationIdOrderByName(user.organizationId()).stream()
                .map(WarehouseEntity::toView)
                .toList());
    }

    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN')")
    public ApiResponse<List<UserView>> listUsers(Authentication authentication) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        return ApiResponse.of(users.findAll().stream()
                .filter(candidate -> candidate.getOrganizationId().equals(user.organizationId()))
                .map(candidate -> new UserView(candidate.getId(), candidate.getEmail(), candidate.getDisplayName(),
                        candidate.getRole(), candidate.isActive()))
                .toList());
    }
}
