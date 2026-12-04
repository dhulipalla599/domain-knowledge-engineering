package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain;

import java.util.Set;

/** Lifecycle of a professional claim from the provider's (billing) point of view. */
public enum ClaimStatus {
    DRAFT, SUBMITTED, ACCEPTED, REJECTED, PAID, DENIED;

    /** Legal next states. REJECTED claims are corrected and resubmitted; PAID and DENIED are final here. */
    public Set<ClaimStatus> next() {
        return switch (this) {
            case DRAFT, REJECTED -> Set.of(SUBMITTED);
            case SUBMITTED -> Set.of(ACCEPTED, REJECTED);
            case ACCEPTED -> Set.of(PAID, DENIED);
            case PAID, DENIED -> Set.of();
        };
    }

    public boolean canMoveTo(ClaimStatus target) {
        return next().contains(target);
    }
}
