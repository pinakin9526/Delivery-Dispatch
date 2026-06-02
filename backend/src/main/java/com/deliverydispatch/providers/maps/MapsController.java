package com.deliverydispatch.providers.maps;

import com.deliverydispatch.config.DispatchProperties;
import com.deliverydispatch.shared.api.ApiResponse;
import com.deliverydispatch.system.SystemSettingsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/maps")
public class MapsController {

    private final DispatchProperties properties;
    private final SystemSettingsService settings;
    private final MapsProvider mapsProvider;

    public MapsController(DispatchProperties properties, SystemSettingsService settings, MapsProvider mapsProvider) {
        this.properties = properties;
        this.settings = settings;
        this.mapsProvider = mapsProvider;
    }

    @GetMapping("/config")
    @PreAuthorize("isAuthenticated()")
    ApiResponse<MapConfigView> config() {
        String apiKey = properties.maps().apiKey();
        return ApiResponse.of(new MapConfigView(
                settings.mapProvider(),
                "https://tile.openstreetmap.org/{z}/{x}/{y}.png",
                apiKey == null ? "" : apiKey,
                apiKey != null && !apiKey.isBlank()
        ));
    }

    @PostMapping("/geocode")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','DISPATCHER')")
    ApiResponse<GeocodeResult> geocode(@RequestBody MapRequest request) {
        return ApiResponse.of(mapsProvider.geocode(request.address()));
    }

    @PostMapping("/route-estimate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','DISPATCHER')")
    ApiResponse<RouteEstimate> route(@RequestBody MapRequest request) {
        return ApiResponse.of(mapsProvider.estimateRoute(request.originAddress(), request.destinationAddress()));
    }
}
