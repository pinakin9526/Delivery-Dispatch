package com.deliverydispatch.checkpoint;

import com.deliverydispatch.shared.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/tracking")
public class PublicTrackingController {

    private final CheckpointService checkpointService;

    public PublicTrackingController(CheckpointService checkpointService) {
        this.checkpointService = checkpointService;
    }

    @GetMapping("/{token}")
    ApiResponse<PublicTrackingView> tracking(@PathVariable String token) {
        return ApiResponse.of(checkpointService.getPublicTracking(token));
    }
}
