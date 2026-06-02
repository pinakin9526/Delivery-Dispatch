package com.deliverydispatch.system;

import com.deliverydispatch.config.DispatchProperties;
import com.deliverydispatch.shared.api.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/system")
public class SystemController {

    private final DispatchProperties properties;
    private final SystemSettingsService settingsService;

    public SystemController(DispatchProperties properties, SystemSettingsService settingsService) {
        this.properties = properties;
        this.settingsService = settingsService;
    }

    @GetMapping
    ApiResponse<SystemStatus> status() {
        return ApiResponse.of(new SystemStatus(
                "delivery-dispatch",
                properties.deploymentMode(),
                List.of("local", "saas", "self-host", "test"),
                List.of("identity", "tenant", "dispatch", "tracking", "warehouse", "inventory",
                        "fleet", "billing", "notifications", "integrations", "analytics", "sync"),
                settingsService.publicBaseUrl(),
                settingsService.mapProvider()
        ));
    }

    @PutMapping("/public-access")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN')")
    ApiResponse<SystemSettingsService.PublicAccessSettings> publicAccess(@RequestBody SystemSettingsService.PublicAccessSettings request) {
        return ApiResponse.of(settingsService.updatePublicAccess(request));
    }

    record SystemStatus(String service, String deploymentMode, List<String> profiles, List<String> modules,
                        String publicBaseUrl, String mapProvider) {
    }
}
