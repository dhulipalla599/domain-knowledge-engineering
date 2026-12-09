package com.dke.insurance.first_notice_of_loss_and_claims_processing.domain;

import java.util.Set;

/** Claim lifecycle. Each status lists the statuses it may legally move to. */
public enum ClaimStatus {
    REPORTED,
    COVERAGE_CONFIRMED,
    REFERRED_TO_SIU,
    APPROVED,
    PAID,
    DENIED,
    CLOSED;

    public Set<ClaimStatus> next() {
        return switch (this) {
            case REPORTED -> Set.of(COVERAGE_CONFIRMED, DENIED);
            case COVERAGE_CONFIRMED -> Set.of(REFERRED_TO_SIU, APPROVED, DENIED);
            case REFERRED_TO_SIU -> Set.of(COVERAGE_CONFIRMED, DENIED);
            case APPROVED -> Set.of(PAID);
            case PAID, DENIED -> Set.of(CLOSED);
            case CLOSED -> Set.of();
        };
    }

    public boolean canMoveTo(ClaimStatus target) {
        return next().contains(target);
    }
}
