package com.deliverydispatch.tracking;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.deliverydispatch.auth.CurrentUser;
import com.deliverydispatch.tenant.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TrackingService {

    private final TrackingEventRepository events;

    public TrackingService(TrackingEventRepository events) {
        this.events = events;
    }

    @Transactional
    public TrackingEventView record(CurrentUser user, TrackingEventRequest request) {
        UUID organizationId = user == null ? TenantContext.demo().organizationId() : user.organizationId();
        return events.findByOrganizationIdAndIdempotencyKey(organizationId, request.idempotencyKey())
                .map(TrackingEventEntity::toView)
                .orElseGet(() -> events.save(new TrackingEventEntity(
                UUID.randomUUID(),
                organizationId,
                request.orderId(),
                request.actorId() == null && user != null ? user.id() : request.actorId(),
                request.eventType(),
                request.idempotencyKey(),
                request.latitude(),
                request.longitude(),
                request.occurredAt(),
                request.payload() == null ? Map.of() : request.payload()
        )).toView());
    }

    public List<TrackingEventView> list(CurrentUser user, UUID orderId) {
        UUID organizationId = user == null ? TenantContext.demo().organizationId() : user.organizationId();
        List<TrackingEventEntity> results = orderId == null
                ? events.findByOrganizationIdOrderByOccurredAt(organizationId)
                : events.findByOrganizationIdAndOrderIdOrderByOccurredAt(organizationId, orderId);
        return results.stream()
                .map(TrackingEventEntity::toView)
                .toList();
    }
}
