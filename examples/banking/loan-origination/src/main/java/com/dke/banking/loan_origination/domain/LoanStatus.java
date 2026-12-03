package com.dke.banking.loan_origination.domain;

import java.util.EnumSet;
import java.util.Set;

/** Lifecycle of a loan application. Terminal states: DECLINED, FUNDED, WITHDRAWN. */
public enum LoanStatus {
    SUBMITTED, REFERRED, APPROVED, DECLINED, ACCEPTED, FUNDED, WITHDRAWN;

    /** Statuses that block the same applicant from opening a second application. */
    public static final Set<LoanStatus> OPEN = EnumSet.of(SUBMITTED, REFERRED, APPROVED, ACCEPTED);

    public boolean canTransitionTo(LoanStatus next) {
        return switch (this) {
            case SUBMITTED -> next == APPROVED || next == DECLINED || next == REFERRED || next == WITHDRAWN;
            case REFERRED -> next == APPROVED || next == DECLINED || next == WITHDRAWN;
            case APPROVED -> next == ACCEPTED || next == WITHDRAWN;
            case ACCEPTED -> next == FUNDED;
            case DECLINED, FUNDED, WITHDRAWN -> false;
        };
    }
}
