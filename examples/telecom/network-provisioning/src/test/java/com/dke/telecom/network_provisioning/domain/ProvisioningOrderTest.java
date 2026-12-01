package com.dke.telecom.network_provisioning.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class ProvisioningOrderTest {

    private static final Instant NOW = Instant.parse("2026-12-01T09:00:00Z");

    private ProvisioningOrder newOrder() {
        return new ProvisioningOrder("PO-1", "CRM-1", "ACC-1", "LDS", 500, NOW);
    }

    @Test
    void happyPathReachesActive() {
        ProvisioningOrder order = newOrder();
        order.reserve("LDS-OLT1-P02", 102, NOW);
        order.startActivation(NOW);
        order.activate(NOW);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.ACTIVE);
        assertThat(order.getPortId()).isEqualTo("LDS-OLT1-P02");
    }

    @Test
    void cannotActivateWithoutReservingResources() {
        ProvisioningOrder order = newOrder();
        assertThatThrownBy(() -> order.startActivation(NOW))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Order PO-1 cannot move from RECEIVED to ACTIVATING");
    }

    @Test
    void activeServiceCannotBeCancelled() {
        ProvisioningOrder order = newOrder();
        order.reserve("LDS-OLT1-P02", 102, NOW);
        order.startActivation(NOW);
        order.activate(NOW);
        assertThatThrownBy(() -> order.cancel(NOW)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void terminalStatesHaveNoExits() {
        assertThat(OrderStatus.ACTIVE.allowedNext()).isEmpty();
        assertThat(OrderStatus.FAILED.allowedNext()).isEmpty();
        assertThat(OrderStatus.CANCELLED.allowedNext()).isEmpty();
    }

    @Test
    void portCannotBeAssignedTwice() {
        AccessPort port = new AccessPort("LDS-OLT1-P02", "LDS", 1000, 102);
        port.assignTo("PO-1");
        assertThatThrownBy(() -> port.assignTo("PO-2")).isInstanceOf(IllegalStateException.class);
        port.release();
        assertThat(port.isFree()).isTrue();
    }
}
