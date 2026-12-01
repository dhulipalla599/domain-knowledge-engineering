package com.dke.telecom.network_provisioning.domain;

import java.time.Instant;

/** Published to topic provisioning.order-failed. Order management decides whether to retry or tell the customer. */
public record ProvisioningFailed(String orderId, String externalOrderId, String reason, Instant failedAt) {
    public static final String TOPIC = "provisioning.order-failed";
}
