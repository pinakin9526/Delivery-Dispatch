package com.deliverydispatch.config;

import com.deliverydispatch.auth.AppRole;
import com.deliverydispatch.auth.AppUser;
import com.deliverydispatch.auth.AppUserRepository;
import com.deliverydispatch.auth.AuthProvider;
import com.deliverydispatch.tenant.TenantContext;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DataSeeder implements CommandLineRunner {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!users.existsByRole(AppRole.ORG_ADMIN)) {
            users.save(new AppUser(
                    UUID.fromString("00000000-0000-0000-0000-000000000301"),
                    TenantContext.demo().organizationId(),
                    "admin@delivery.local",
                    "Local Admin",
                    AppRole.ORG_ADMIN,
                    AuthProvider.PASSWORD,
                    passwordEncoder.encode("admin123"),
                    null
            ));
        }
    }
}
