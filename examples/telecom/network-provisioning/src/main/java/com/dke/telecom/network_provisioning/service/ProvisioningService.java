package com.dke.telecom.network_provisioning.service;

import com.dke.telecom.network_provisioning.domain.AccessPort;
import com.dke.telecom.network_provisioning.domain.ProvisioningFailed;
import com.dke.telecom.network_provisioning.domain.ProvisioningOrder;
import com.dke.telecom.network_provisioning.domain.ServiceActivated;
import com.dke.telecom.network_provisioning.integration.NetworkActivator;
import com.dke.telecom.network_provisioning.integration.NetworkActivator.ActivationResult;
import com.dke.telecom.network_provisioning.repository.AccessPortRepository;
import com.dke.telecom.network_provisioning.repository.ProvisioningOrderRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProvisioningService {

    private final ProvisioningOrderRepository orders;
    private final AccessPortRepository ports;
    private final NetworkActivator activator;
    private final ApplicationEventPublisher publisher;
    private final Clock clock;

    public ProvisioningService(ProvisioningOrderRepository orders, AccessPortRepository ports,
                               NetworkActivator activator, ApplicationEventPublisher publisher, Clock clock) {
        this.orders = orders;
        this.ports = ports;
        this.activator = activator;
        this.publisher = publisher;
        this.clock = clock;
    }

    public record Submission(ProvisioningOrder order, boolean created) {
    }

    /** Idempotent per externalOrderId: reserve a port, configure the network, compensate on failure. */
    @Transactional
    public Submission submit(String externalOrderId, String accountId, String exchangeCode, int bandwidthMbps) {
        Optional<ProvisioningOrder> existing = orders.findByExternalOrderId(externalOrderId);
        if (existing.isPresent()) {
            if (!existing.get().sameRequestAs(accountId, exchangeCode, bandwidthMbps)) {
                throw new ProvisioningRuleException(HttpStatus.CONFLICT,
                        "External order %s was already used with different details".formatted(externalOrderId));
            }
            return new Submission(existing.get(), false);
        }
        if (!ports.existsByExchangeCode(exchangeCode)) {
            throw new ProvisioningRuleException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Exchange %s is not in the network footprint".formatted(exchangeCode));
        }
        AccessPort port = ports
                .findFirstByExchangeCodeAndAssignedOrderIdIsNullAndMaxBandwidthMbpsGreaterThanEqualOrderByPortIdAsc(
                        exchangeCode, bandwidthMbps)
                .orElseThrow(() -> new ProvisioningRuleException(HttpStatus.CONFLICT,
                        "No free port in exchange %s supports %d Mbps".formatted(exchangeCode, bandwidthMbps)));

        Instant now = clock.instant();
        String orderId = "PO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        ProvisioningOrder order = new ProvisioningOrder(orderId, externalOrderId, accountId,
                exchangeCode, bandwidthMbps, now);
        port.assignTo(orderId);
        order.reserve(port.getPortId(), port.getVlanId(), now);
        order.startActivation(now);
        order = orders.save(order);

        ActivationResult result = activator.activate(orderId, port.getPortId(), port.getVlanId(), bandwidthMbps);
        Instant done = clock.instant();
        if (result.success()) {
            order.activate(done);
            publisher.publishEvent(new ServiceActivated(orderId, externalOrderId, accountId,
                    port.getPortId(), port.getVlanId(), bandwidthMbps, done));
        } else {
            port.release();
            order.fail(result.message(), done);
            publisher.publishEvent(new ProvisioningFailed(orderId, externalOrderId, result.message(), done));
        }
        return new Submission(order, true);
    }

    /** Only orders that have not touched the network can be cancelled; live services need a cease order. */
    @Transactional
    public ProvisioningOrder cancel(String orderId) {
        ProvisioningOrder order = get(orderId);
        order.cancel(clock.instant()); // throws IllegalStateException for ACTIVATING, ACTIVE, FAILED, CANCELLED
        if (order.getPortId() != null) {
            ports.findById(order.getPortId()).ifPresent(AccessPort::release);
        }
        return order;
    }

    @Transactional(readOnly = true)
    public ProvisioningOrder get(String orderId) {
        return orders.findById(orderId).orElseThrow(() -> new ProvisioningRuleException(
                HttpStatus.NOT_FOUND, "Unknown provisioning order " + orderId));
    }
}
