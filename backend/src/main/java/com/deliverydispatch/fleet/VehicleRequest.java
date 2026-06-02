package com.deliverydispatch.fleet;

import jakarta.validation.constraints.NotBlank;

public record VehicleRequest(
        @NotBlank String registrationNumber,
        @NotBlank String vehicleType,
        String assignedDriverName,
        String availabilityStatus
) {
}
