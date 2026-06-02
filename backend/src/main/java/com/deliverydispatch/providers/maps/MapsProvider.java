package com.deliverydispatch.providers.maps;

public interface MapsProvider {

    GeocodeResult geocode(String address);

    RouteEstimate estimateRoute(String originAddress, String destinationAddress);
}
