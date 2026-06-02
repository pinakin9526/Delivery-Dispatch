package com.deliverydispatch.providers.cloudrelay;

import java.util.Map;

public interface CloudRelayProvider {

    void publish(String tenantId, String stream, Map<String, Object> payload);
}
