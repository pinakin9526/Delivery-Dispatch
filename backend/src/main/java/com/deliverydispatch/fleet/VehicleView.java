package com.deliverydispatch.fleet;

import java.util.UUID;

public record VehicleView(
        UUID id,
        String registrationNumber,
        String vehicleType,
        String assignedDriverName,
        String availabilityStatus
) {
}
