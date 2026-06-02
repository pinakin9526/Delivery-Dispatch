package com.deliverydispatch.auth;

import java.util.List;
import java.util.UUID;

public final class AuthResponses {

    private AuthResponses() {
    }

    public record LoginRequest(String email, String password) {
    }

    public record OAuthLoginRequest(String email, String displayName, String providerSubject, AppRole requestedRole) {
    }

    public record AuthUser(UUID id, UUID organizationId, String email, String displayName, AppRole role, List<String> permissions) {
    }

    public record AuthResponse(String token, AuthUser user) {
    }
}
