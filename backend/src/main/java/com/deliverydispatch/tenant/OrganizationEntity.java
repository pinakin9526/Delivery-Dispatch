package com.deliverydispatch.tenant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "organizations")
public class OrganizationEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String slug;
    @Column(nullable = false)
    private String timezone;
    @Column(nullable = false, length = 3)
    private String currency;
    @Column(name = "deployment_mode", nullable = false)
    private String deploymentMode;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected OrganizationEntity() {
    }

    public OrganizationSummary toSummary() {
        return new OrganizationSummary(id, name, slug, timezone, currency, deploymentMode);
    }
}
