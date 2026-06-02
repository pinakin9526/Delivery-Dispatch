package com.deliverydispatch.checkpoint;

import com.deliverydispatch.auth.CurrentUser;
import com.deliverydispatch.shared.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders/{orderId}/tracking-links")
public class OrderTrackingLinkController {

    private final CheckpointService checkpointService;

    public OrderTrackingLinkController(CheckpointService checkpointService) {
        this.checkpointService = checkpointService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','DISPATCHER','SUPPORT_AGENT')")
    ApiResponse<TrackingLinkView> create(Authentication authentication, @PathVariable UUID orderId,
                                         @Valid @RequestBody CreateTrackingLinkRequest request) {
        return ApiResponse.of(checkpointService.createLink((CurrentUser) authentication.getPrincipal(), orderId, request));
    }
}
