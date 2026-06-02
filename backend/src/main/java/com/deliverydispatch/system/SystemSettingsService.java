package com.deliverydispatch.system;

import com.deliverydispatch.config.DispatchProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SystemSettingsService {

    public static final String PUBLIC_BASE_URL = "dispatch.public-base-url";
    public static final String MAP_PROVIDER = "dispatch.maps.provider";

    private final SystemSettingRepository settings;
    private final DispatchProperties properties;

    public SystemSettingsService(SystemSettingRepository settings, DispatchProperties properties) {
        this.settings = settings;
        this.properties = properties;
    }

    public String publicBaseUrl() {
        return settings.findById(PUBLIC_BASE_URL)
                .map(SystemSettingEntity::getValue)
                .orElse(properties.publicBaseUrl());
    }

    public String mapProvider() {
        return settings.findById(MAP_PROVIDER)
                .map(SystemSettingEntity::getValue)
                .orElse(properties.maps().provider());
    }

    @Transactional
    public PublicAccessSettings updatePublicAccess(PublicAccessSettings request) {
        upsert(PUBLIC_BASE_URL, request.publicBaseUrl());
        upsert(MAP_PROVIDER, request.mapProvider());
        return current();
    }

    public PublicAccessSettings current() {
        return new PublicAccessSettings(publicBaseUrl(), mapProvider(), true);
    }

    private void upsert(String key, String value) {
        SystemSettingEntity setting = settings.findById(key).orElseGet(() -> new SystemSettingEntity(key, value));
        setting.setValue(value);
        settings.save(setting);
    }

    public record PublicAccessSettings(String publicBaseUrl, String mapProvider, boolean publicCheckpointLinksEnabled) {
    }
}
