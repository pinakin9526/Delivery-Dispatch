package com.deliverydispatch.auth;

import com.deliverydispatch.auth.AuthResponses.AuthResponse;
import com.deliverydispatch.auth.AuthResponses.AuthUser;
import com.deliverydispatch.auth.AuthResponses.LoginRequest;
import com.deliverydispatch.auth.AuthResponses.OAuthLoginRequest;
import com.deliverydispatch.tenant.TenantContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthTokenService tokenService;

    public AuthService(AppUserRepository users, PasswordEncoder passwordEncoder, AuthTokenService tokenService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public AuthResponse login(LoginRequest request) {
        AppUser user = users.findByEmailIgnoreCase(request.email())
                .filter(AppUser::isActive)
                .filter(candidate -> candidate.getPasswordHash() != null)
                .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPasswordHash()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        user.markLogin();
        users.save(user);
        return response(user);
    }

    public AuthResponse oauth(AuthProvider provider, OAuthLoginRequest request) {
        AppUser user = users.findByAuthProviderAndProviderSubject(provider, request.providerSubject())
                .or(() -> users.findByEmailIgnoreCase(request.email()))
                .orElseGet(() -> users.save(new AppUser(
                        UUID.randomUUID(),
                        TenantContext.demo().organizationId(),
                        request.email(),
                        request.displayName(),
                        request.requestedRole() == null ? AppRole.DISPATCHER : request.requestedRole(),
                        provider,
                        null,
                        request.providerSubject()
                )));
        user.markLogin();
        users.save(user);
        return response(user);
    }

    public AuthUser toAuthUser(AppUser user) {
        return new AuthUser(
                user.getId(),
                user.getOrganizationId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getRole(),
                permissions(user.getRole())
        );
    }

    public List<String> permissions(AppRole role) {
        return switch (role) {
            case SUPER_ADMIN, ORG_ADMIN -> List.of("manage_all", "dispatch", "warehouse", "fleet", "billing", "settings");
            case DISPATCHER -> List.of("dispatch", "tracking_links", "tracking_events");
            case WAREHOUSE_STAFF -> List.of("warehouse", "tracking_events");
            case FLEET_MANAGER -> List.of("fleet", "dispatch_read");
            case BILLING_MANAGER -> List.of("billing", "dispatch_read");
            case SUPPORT_AGENT -> List.of("dispatch_read", "tracking_links");
            case DRIVER -> List.of("driver_updates", "tracking_events");
            case CUSTOMER -> List.of("tracking_read");
        };
    }

    private AuthResponse response(AppUser user) {
        return new AuthResponse(tokenService.issue(user), toAuthUser(user));
    }
}
