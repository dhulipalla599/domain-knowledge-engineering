package com.dke.telecom.network_provisioning.domain;

import java.util.Set;

/** Lifecycle of a provisioning order. Terminal states have no outgoing transitions. */
public enum OrderStatus {
    RECEIVED,
    RESOURCES_RESERVED,
    ACTIVATING,
    ACTIVE,
    FAILED,
    CANCELLED;

    public Set<OrderStatus> allowedNext() {
        return switch (this) {
            case RECEIVED -> Set.of(RESOURCES_RESERVED, FAILED, CANCELLED);
            case RESOURCES_RESERVED -> Set.of(ACTIVATING, CANCELLED);
            case ACTIVATING -> Set.of(ACTIVE, FAILED);
            case ACTIVE, FAILED, CANCELLED -> Set.of();
        };
    }

    public boolean canMoveTo(OrderStatus next) {
        return allowedNext().contains(next);
    }
}
