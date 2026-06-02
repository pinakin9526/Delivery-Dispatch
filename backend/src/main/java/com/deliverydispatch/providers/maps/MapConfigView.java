package com.deliverydispatch.providers.maps;

public record MapConfigView(
        String provider,
        String tileUrlTemplate,
        String googleMapsApiKey,
        boolean googleEnabled
) {
}
