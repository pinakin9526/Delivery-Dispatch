package com.deliverydispatch.tracking;

import com.deliverydispatch.auth.CurrentUser;
import com.deliverydispatch.shared.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tracking/events")
public class TrackingController {

    private final TrackingService trackingService;

    public TrackingController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','DISPATCHER','WAREHOUSE_STAFF','DRIVER','SUPPORT_AGENT')")
    ApiResponse<TrackingEventView> record(Authentication authentication, @Valid @RequestBody TrackingEventRequest request) {
        return ApiResponse.of(trackingService.record((CurrentUser) authentication.getPrincipal(), request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','DISPATCHER','WAREHOUSE_STAFF','DRIVER','SUPPORT_AGENT','CUSTOMER')")
    ApiResponse<List<TrackingEventView>> list(Authentication authentication, @RequestParam(required = false) UUID orderId) {
        return ApiResponse.of(trackingService.list((CurrentUser) authentication.getPrincipal(), orderId));
    }
}
