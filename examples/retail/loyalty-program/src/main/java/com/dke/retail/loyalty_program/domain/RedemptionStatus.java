package com.dke.retail.loyalty_program.domain;

/** Lifecycle of a redemption: points are held at checkout, then confirmed on payment or released. */
public enum RedemptionStatus {
    RESERVED,
    CONFIRMED,
    RELEASED;

    public boolean canMoveTo(RedemptionStatus next) {
        return this == RESERVED && (next == CONFIRMED || next == RELEASED);
    }
}
