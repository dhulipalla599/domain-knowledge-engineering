package com.dke.banking.fraud_detection.domain;

import java.util.Set;

/** Lifecycle of a fraud alert (case). CONFIRMED_FRAUD and FALSE_POSITIVE are final. */
public enum AlertStatus {
    OPEN,
    UNDER_REVIEW,
    CONFIRMED_FRAUD,
    FALSE_POSITIVE;

    public Set<AlertStatus> allowedNext() {
        return switch (this) {
            case OPEN -> Set.of(UNDER_REVIEW);
            case UNDER_REVIEW -> Set.of(CONFIRMED_FRAUD, FALSE_POSITIVE);
            case CONFIRMED_FRAUD, FALSE_POSITIVE -> Set.of();
        };
    }

    public boolean canMoveTo(AlertStatus next) {
        return allowedNext().contains(next);
    }

    public boolean isFinal() {
        return allowedNext().isEmpty();
    }
}
