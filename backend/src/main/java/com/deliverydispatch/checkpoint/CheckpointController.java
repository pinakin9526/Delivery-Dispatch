package com.deliverydispatch.checkpoint;

import com.deliverydispatch.shared.api.ApiResponse;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/checkpoints")
public class CheckpointController {

    private final CheckpointService checkpointService;

    public CheckpointController(CheckpointService checkpointService) {
        this.checkpointService = checkpointService;
    }

    @PostMapping("/{token}")
    ApiResponse<CheckpointReceipt> submitToken(@PathVariable String token, @Valid @RequestBody CheckpointSubmissionRequest request,
                                               HttpServletRequest servletRequest) {
        return ApiResponse.of(checkpointService.submit(token, request, servletRequest));
    }
}
