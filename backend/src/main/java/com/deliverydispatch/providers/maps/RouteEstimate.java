package com.deliverydispatch.providers.maps;

public record RouteEstimate(
        long distanceMeters,
        long durationSeconds,
        String encodedPolyline,
        String provider
) {
}
