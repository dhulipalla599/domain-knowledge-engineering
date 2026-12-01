package com.dke.telecom.network_provisioning.integration;

/**
 * Port to the network: pushes configuration to the access node (in production via a
 * domain controller / NETCONF / vendor EMS). Must be idempotent per orderId.
 */
public interface NetworkActivator {

    ActivationResult activate(String orderId, String portId, int vlanId, int bandwidthMbps);

    record ActivationResult(boolean success, String message) {
    }
}
