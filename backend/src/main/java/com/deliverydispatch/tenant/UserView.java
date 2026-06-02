package com.deliverydispatch.tenant;

import com.deliverydispatch.auth.AppRole;

import java.util.UUID;

public record UserView(UUID id, String email, String displayName, AppRole role, boolean active) {
}
