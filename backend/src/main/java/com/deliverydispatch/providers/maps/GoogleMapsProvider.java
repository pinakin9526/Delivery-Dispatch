package com.deliverydispatch.providers.maps;

import com.deliverydispatch.config.DispatchProperties;
import org.springframework.stereotype.Component;

@Component
public class GoogleMapsProvider implements MapsProvider {

    private final DispatchProperties properties;

    public GoogleMapsProvider(DispatchProperties properties) {
        this.properties = properties;
    }

    @Override
    public GeocodeResult geocode(String address) {
        return new GeocodeResult(address, 0, 0, "google-provider-not-wired");
    }

    @Override
    public RouteEstimate estimateRoute(String originAddress, String destinationAddress) {
        String provider = properties.maps() == null ? "google" : properties.maps().provider();
        return new RouteEstimate(0, 0, "", provider);
    }
}
