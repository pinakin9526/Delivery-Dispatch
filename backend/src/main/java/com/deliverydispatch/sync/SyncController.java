package com.deliverydispatch.sync;

import com.deliverydispatch.auth.CurrentUser;
import com.deliverydispatch.shared.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sync")
public class SyncController {

    private final SyncEventRepository syncEvents;

    public SyncController(SyncEventRepository syncEvents) {
        this.syncEvents = syncEvents;
    }

    @PostMapping("/events")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORG_ADMIN','DISPATCHER','WAREHOUSE_STAFF','DRIVER')")
    ApiResponse<SyncBatchResponse> push(Authentication authentication, @Valid @RequestBody SyncBatchRequest request) {
        CurrentUser user = (CurrentUser) authentication.getPrincipal();
        List<String> accepted = new ArrayList<>();
        List<String> duplicates = new ArrayList<>();
        for (SyncEventRequest event : request.events()) {
            String key = event.sourceDeviceId() + ":" + event.stream() + ":" + event.sequenceNumber();
            if (syncEvents.findByOrganizationIdAndSourceDeviceIdAndStreamAndSequenceNumber(
                    user.organizationId(), event.sourceDeviceId(), event.stream(), event.sequenceNumber()).isPresent()) {
                duplicates.add(key);
            } else {
                syncEvents.save(new SyncEventEntity(UUID.randomUUID(), user.organizationId(), event));
                accepted.add(key);
            }
        }
        return ApiResponse.of(new SyncBatchResponse(accepted, duplicates, List.of(), Instant.now()));
    }
}
