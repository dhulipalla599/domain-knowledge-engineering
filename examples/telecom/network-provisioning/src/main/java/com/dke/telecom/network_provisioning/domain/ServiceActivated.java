package com.dke.telecom.network_provisioning.domain;

import java.time.Instant;

/** Published to topic provisioning.service-activated. Billing starts charging from activatedAt. */
public record ServiceActivated(String orderId, String externalOrderId, String accountId,
                               String portId, int vlanId, int bandwidthMbps, Instant activatedAt) {
    public static final String TOPIC = "provisioning.service-activated";
}
