package com.dke.airline.irregular_operations_irops_and_rebooking.domain;

import java.util.Set;

/**
 * Lifecycle of one passenger's re-accommodation after a disruption.
 * OPEN: no seat found yet (agent queue). PROTECTED: seat held on an alternative flight.
 * CONFIRMED: passenger accepted and the ticket was reissued. REFUNDED: passenger chose a refund.
 */
public enum RebookingStatus {
    OPEN, PROTECTED, CONFIRMED, REFUNDED;

    public Set<RebookingStatus> allowedNext() {
        return switch (this) {
            case OPEN -> Set.of(PROTECTED, REFUNDED);
            case PROTECTED -> Set.of(CONFIRMED, REFUNDED);
            case CONFIRMED, REFUNDED -> Set.of();
        };
    }

    public boolean canMoveTo(RebookingStatus next) {
        return allowedNext().contains(next);
    }
}
