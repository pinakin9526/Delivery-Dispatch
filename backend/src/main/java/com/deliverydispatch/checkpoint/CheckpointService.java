package com.deliverydispatch.checkpoint;

import com.deliverydispatch.auth.CurrentUser;
import com.deliverydispatch.config.DispatchProperties;
import com.deliverydispatch.dispatch.DispatchService;
import com.deliverydispatch.dispatch.OrderEntity;
import com.deliverydispatch.system.SystemSettingsService;
import com.deliverydispatch.tracking.TrackingEventRequest;
import com.deliverydispatch.tracking.TrackingEventType;
import com.deliverydispatch.tracking.TrackingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class CheckpointService {

    private final CheckpointTokenRepository tokens;
    private final CheckpointAuditRepository audits;
    private final DispatchService dispatchService;
    private final TrackingService trackingService;
    private final DispatchProperties properties;
    private final SystemSettingsService settingsService;

    public CheckpointService(CheckpointTokenRepository tokens, CheckpointAuditRepository audits,
                             DispatchService dispatchService, TrackingService trackingService,
                             DispatchProperties properties, SystemSettingsService settingsService) {
        this.tokens = tokens;
        this.audits = audits;
        this.dispatchService = dispatchService;
        this.trackingService = trackingService;
        this.properties = properties;
        this.settingsService = settingsService;
    }

    @Transactional
    public TrackingLinkView createLink(CurrentUser user, UUID orderId, CreateTrackingLinkRequest request) {
        OrderEntity order = dispatchService.getForOrganization(orderId, user.organizationId());
        Set<CheckpointAction> actions = request.allowedActions() == null || request.allowedActions().isEmpty()
                ? Set.of(CheckpointAction.PICKUP, CheckpointAction.WAREHOUSE_SCAN, CheckpointAction.OUT_FOR_DELIVERY,
                CheckpointAction.FAILED_ATTEMPT, CheckpointAction.DELIVERED, CheckpointAction.RETURN)
                : request.allowedActions();
        String rawToken = UUID.randomUUID() + "-" + Long.toUnsignedString(System.nanoTime(), 36);
        Instant expiresAt = Instant.now().plusSeconds((request.ttlMinutes() == null ? 60L * 24L * 7L : request.ttlMinutes()) * 60L);
        CheckpointTokenEntity token = tokens.save(new CheckpointTokenEntity(
                UUID.randomUUID(),
                order.getOrganizationId(),
                order.getId(),
                hash(rawToken),
                rawToken,
                "ORDER_CHECKPOINT",
                actions,
                request.replayPolicy() == null ? CheckpointReplayPolicy.ALLOW_MULTIPLE : request.replayPolicy(),
                expiresAt,
                user.id()
        ));
        return toLinkView(token, actions);
    }

    public PublicTrackingView getPublicTracking(String rawToken) {
        CheckpointTokenEntity token = loadUsable(rawToken);
        OrderEntity order = dispatchService.getForOrganization(token.getOrderId(), token.getOrganizationId());
        return new PublicTrackingView(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus(),
                order.getCustomerName(),
                order.getPickupAddress(),
                order.getDeliveryAddress(),
                order.getPickupLatitude(),
                order.getPickupLongitude(),
                order.getDeliveryLatitude(),
                order.getDeliveryLongitude(),
                allowedActions(token),
                token.getExpiresAt()
        );
    }

    @Transactional
    public CheckpointReceipt submit(String rawToken, CheckpointSubmissionRequest request, HttpServletRequest servletRequest) {
        CheckpointTokenEntity token = loadUsable(rawToken);
        if (!token.allows(request.action())) {
            return audit(token, request, servletRequest, false, "Action is not allowed for this link.");
        }
        CheckpointReceipt receipt = audit(token, request, servletRequest, true, "Checkpoint accepted.");
        token.consume();
        tokens.save(token);
        trackingService.record(null, new TrackingEventRequest(
                token.getOrderId(),
                null,
                TrackingEventType.CHECKPOINT_UPDATED,
                "checkpoint-" + receipt.receiptId(),
                request.latitude(),
                request.longitude(),
                receipt.acceptedAt(),
                Map.of(
                        "action", request.action().name(),
                        "otp", request.otp() == null ? "" : request.otp(),
                        "note", request.note() == null ? "" : request.note(),
                        "source", "public-checkpoint"
                )
        ));
        return receipt;
    }

    private CheckpointReceipt audit(CheckpointTokenEntity token, CheckpointSubmissionRequest request,
                                    HttpServletRequest servletRequest, boolean accepted, String message) {
        UUID receiptId = UUID.randomUUID();
        audits.save(new CheckpointAuditEntity(
                receiptId,
                token.getOrganizationId(),
                token.getOrderId(),
                token.getId(),
                request,
                servletRequest.getHeader("User-Agent"),
                servletRequest.getRemoteAddr(),
                accepted,
                message
        ));
        return new CheckpointReceipt(receiptId, request.action(), accepted, Instant.now(), message);
    }

    private CheckpointTokenEntity loadUsable(String rawToken) {
        CheckpointTokenEntity token = tokens.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new IllegalArgumentException("Tracking link not found"));
        if (token.isExpired()) {
            throw new IllegalArgumentException("Tracking link expired");
        }
        if (token.isConsumed()) {
            throw new IllegalArgumentException("Tracking link already used");
        }
        return token;
    }

    private TrackingLinkView toLinkView(CheckpointTokenEntity token, Set<CheckpointAction> actions) {
        String base = settingsService.publicBaseUrl().replaceAll("/+$", "");
        return new TrackingLinkView(
                token.getId(),
                token.getOrderId(),
                token.getToken(),
                base + "/track/" + token.getToken(),
                base + "/checkpoint/" + token.getToken(),
                actions,
                token.getExpiresAt()
        );
    }

    private Set<CheckpointAction> allowedActions(CheckpointTokenEntity token) {
        return Set.of(CheckpointAction.PICKUP, CheckpointAction.WAREHOUSE_SCAN, CheckpointAction.LOAD,
                CheckpointAction.OUT_FOR_DELIVERY, CheckpointAction.FAILED_ATTEMPT, CheckpointAction.DELIVERED,
                CheckpointAction.RETURN).stream()
                .filter(token::allows)
                .collect(java.util.stream.Collectors.toSet());
    }

    private String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String value = rawToken + ":" + properties.trackingLinkSecret();
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to hash checkpoint token", exception);
        }
    }
}
