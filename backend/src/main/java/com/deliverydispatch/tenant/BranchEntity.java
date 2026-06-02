package com.deliverydispatch.tenant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "branches")
public class BranchEntity {
    @Id
    private UUID id;
    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String code;
    private String address;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected BranchEntity() {
    }

    public BranchView toView() {
        return new BranchView(id, name, code, address);
    }
}
