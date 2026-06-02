package com.deliverydispatch.fleet;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "vehicles")
public class VehicleEntity {
    @Id
    private UUID id;
    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;
    @Column(name = "registration_number", nullable = false)
    private String registrationNumber;
    @Column(name = "vehicle_type", nullable = false)
    private String vehicleType;
    @Column(name = "assigned_driver_name")
    private String assignedDriverName;
    @Column(name = "availability_status", nullable = false)
    private String availabilityStatus;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected VehicleEntity() {
    }

    public VehicleEntity(UUID id, UUID organizationId, VehicleRequest request) {
        this.id = id;
        this.organizationId = organizationId;
        this.registrationNumber = request.registrationNumber();
        this.vehicleType = request.vehicleType();
        this.assignedDriverName = request.assignedDriverName();
        this.availabilityStatus = request.availabilityStatus() == null ? "AVAILABLE" : request.availabilityStatus();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public VehicleView toView() {
        return new VehicleView(id, registrationNumber, vehicleType, assignedDriverName, availabilityStatus);
    }
}
