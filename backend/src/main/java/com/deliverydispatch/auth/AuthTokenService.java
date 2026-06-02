package com.deliverydispatch.auth;

import com.deliverydispatch.config.DispatchProperties;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class AuthTokenService {

    private final DispatchProperties properties;

    public AuthTokenService(DispatchProperties properties) {
        this.properties = properties;
    }

    public String issue(AppUser user) {
        long expiry = Instant.now().plusSeconds(60 * 60 * 12).getEpochSecond();
        String payload = user.getId() + "|" + user.getOrganizationId() + "|" + user.getRole() + "|" + expiry;
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        return encodedPayload + "." + sign(encodedPayload);
    }

    public TokenClaims verify(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 2 || !sign(parts[0]).equals(parts[1])) {
            throw new IllegalArgumentException("Invalid token");
        }
        String payload = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
        String[] values = payload.split("\\|");
        if (values.length != 4) {
            throw new IllegalArgumentException("Invalid token payload");
        }
        long expiry = Long.parseLong(values[3]);
        if (Instant.now().getEpochSecond() > expiry) {
            throw new IllegalArgumentException("Token expired");
        }
        return new TokenClaims(UUID.fromString(values[0]), UUID.fromString(values[1]), AppRole.valueOf(values[2]));
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(properties.trackingLinkSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to sign token", exception);
        }
    }

    public record TokenClaims(UUID userId, UUID organizationId, AppRole role) {
    }
}
