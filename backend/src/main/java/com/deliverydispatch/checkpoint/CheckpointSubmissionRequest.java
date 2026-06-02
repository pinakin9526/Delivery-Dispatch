package com.deliverydispatch.checkpoint;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record CheckpointSubmissionRequest(
        @NotBlank String token,
        @NotNull CheckpointAction action,
        String otp,
        String note,
        Double latitude,
        Double longitude,
        Map<String, Object> proof
) {
}
