package com.deliverydispatch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "dispatch")
public record DispatchProperties(
        String deploymentMode,
        String apiBasePath,
        String publicBaseUrl,
        String trackingLinkSecret,
        Maps maps,
        Storage storage,
        CloudRelay cloudRelay
) {
    public record Maps(String provider, String apiKey) {
    }

    public record Storage(String provider, String localPath) {
    }

    public record CloudRelay(boolean enabled) {
    }
}
