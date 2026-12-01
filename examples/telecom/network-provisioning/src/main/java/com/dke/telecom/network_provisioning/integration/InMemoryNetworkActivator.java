package com.dke.telecom.network_provisioning.integration;

import java.util.Set;
import org.springframework.stereotype.Component;

/** Deterministic stand-in for the network controller. Ports listed as faulty always time out. */
@Component
public class InMemoryNetworkActivator implements NetworkActivator {

    static final Set<String> FAULTY_PORTS = Set.of("BRS-OLT1-P01");

    @Override
    public ActivationResult activate(String orderId, String portId, int vlanId, int bandwidthMbps) {
        if (FAULTY_PORTS.contains(portId)) {
            return new ActivationResult(false, "Access node did not confirm configuration of " + portId);
        }
        return new ActivationResult(true, "Configured %s vlan %d at %d Mbps".formatted(portId, vlanId, bandwidthMbps));
    }
}
