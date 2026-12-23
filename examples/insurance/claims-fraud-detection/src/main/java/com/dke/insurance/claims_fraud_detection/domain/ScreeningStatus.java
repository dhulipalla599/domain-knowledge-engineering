package com.dke.insurance.claims_fraud_detection.domain;

import java.util.Set;

/** Lifecycle of a screening. Only a person can reach FRAUD_CONFIRMED, via UNDER_INVESTIGATION. */
public enum ScreeningStatus {
    SCREENED, CLEARED, REFERRED, UNDER_INVESTIGATION, FRAUD_CONFIRMED;

    public boolean canMoveTo(ScreeningStatus next) {
        return switch (this) {
            case SCREENED -> Set.of(CLEARED, REFERRED).contains(next);
            case CLEARED -> next == REFERRED;               // new facts can reopen a cleared claim
            case REFERRED -> next == UNDER_INVESTIGATION;
            case UNDER_INVESTIGATION -> Set.of(CLEARED, FRAUD_CONFIRMED).contains(next);
            case FRAUD_CONFIRMED -> false;
        };
    }
}
