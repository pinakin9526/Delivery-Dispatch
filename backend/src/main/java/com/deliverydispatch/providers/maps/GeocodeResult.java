package com.deliverydispatch.providers.maps;

public record GeocodeResult(
        String formattedAddress,
        double latitude,
        double longitude,
        String providerPlaceId
) {
}
