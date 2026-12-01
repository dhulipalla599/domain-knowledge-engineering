package com.dke.telecom.network_provisioning.integration;

import com.dke.telecom.network_provisioning.domain.ProvisioningFailed;
import com.dke.telecom.network_provisioning.domain.ServiceActivated;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Stand-in for the Kafka consumers (billing, order management, customer notifications). */
@Component
public class ProvisioningEventListener {

    private static final Logger log = LoggerFactory.getLogger(ProvisioningEventListener.class);
    private final List<String> received = new CopyOnWriteArrayList<>();

    @EventListener
    public void on(ServiceActivated event) {
        received.add(ServiceActivated.TOPIC + ":" + event.orderId());
        log.info("[{}] {} active on {} - start billing for account {}",
                ServiceActivated.TOPIC, event.orderId(), event.portId(), event.accountId());
    }

    @EventListener
    public void on(ProvisioningFailed event) {
        received.add(ProvisioningFailed.TOPIC + ":" + event.orderId());
        log.warn("[{}] {} failed: {}", ProvisioningFailed.TOPIC, event.orderId(), event.reason());
    }

    public List<String> received() {
        return List.copyOf(received);
    }
}
