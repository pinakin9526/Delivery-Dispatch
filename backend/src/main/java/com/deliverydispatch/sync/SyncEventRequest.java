package com.deliverydispatch.sync;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record SyncEventRequest(
        @NotBlank String sourceDeviceId,
        @NotBlank String stream,
        @NotNull Long sequenceNumber,
        @NotNull Map<String, Object> payload
) {
}
