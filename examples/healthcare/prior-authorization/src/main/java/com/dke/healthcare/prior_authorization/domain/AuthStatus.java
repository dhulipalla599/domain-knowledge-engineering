package com.dke.healthcare.prior_authorization.domain;

/**
 * Lifecycle of a prior authorization request.
 * Automation may approve or pend; only a clinical reviewer may deny (from PENDED).
 */
public enum AuthStatus {
    SUBMITTED, PENDED, APPROVED, DENIED;

    public boolean canTransitionTo(AuthStatus next) {
        return switch (this) {
            case SUBMITTED -> next == APPROVED || next == PENDED;
            case PENDED -> next == APPROVED || next == DENIED;
            case APPROVED, DENIED -> false;
        };
    }
}
