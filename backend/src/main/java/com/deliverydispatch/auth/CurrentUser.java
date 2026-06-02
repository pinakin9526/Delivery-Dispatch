package com.deliverydispatch.auth;

import java.util.UUID;

public record CurrentUser(
        UUID id,
        UUID organizationId,
        String email,
        String displayName,
        AppRole role
) {
    public boolean hasAnyRole(AppRole... roles) {
        for (AppRole candidate : roles) {
            if (role == candidate) {
                return true;
            }
        }
        return false;
    }
}
