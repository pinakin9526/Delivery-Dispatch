package com.deliverydispatch.auth;

import com.deliverydispatch.auth.AuthResponses.AuthResponse;
import com.deliverydispatch.auth.AuthResponses.AuthUser;
import com.deliverydispatch.auth.AuthResponses.LoginRequest;
import com.deliverydispatch.auth.AuthResponses.OAuthLoginRequest;
import com.deliverydispatch.shared.api.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final AppUserRepository users;

    public AuthController(AuthService authService, AppUserRepository users) {
        this.authService = authService;
        this.users = users;
    }

    @PostMapping("/login")
    ApiResponse<AuthResponse> login(@RequestBody LoginRequest request) {
        return ApiResponse.of(authService.login(request));
    }

    @PostMapping("/oauth/google")
    ApiResponse<AuthResponse> google(@RequestBody OAuthLoginRequest request) {
        return ApiResponse.of(authService.oauth(AuthProvider.GOOGLE, request));
    }

    @PostMapping("/oauth/apple")
    ApiResponse<AuthResponse> apple(@RequestBody OAuthLoginRequest request) {
        return ApiResponse.of(authService.oauth(AuthProvider.APPLE, request));
    }

    @PostMapping("/logout")
    ApiResponse<String> logout() {
        return ApiResponse.of("ok");
    }

    @GetMapping("/me")
    ApiResponse<AuthUser> me(Authentication authentication) {
        CurrentUser principal = (CurrentUser) authentication.getPrincipal();
        AppUser user = users.findById(principal.id()).orElseThrow();
        return ApiResponse.of(authService.toAuthUser(user));
    }
}
