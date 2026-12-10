package com.dke.capital_markets.portfolio_accounting_and_positions.domain;

/**
 * Lifecycle of a portfolio transaction.
 * PENDING -> BOOKED -> REVERSED. Booked history is never edited; a mistake is reversed and rebooked.
 */
public enum TransactionStatus {
    PENDING,
    BOOKED,
    REVERSED;

    public boolean canMoveTo(TransactionStatus next) {
        return switch (this) {
            case PENDING -> next == BOOKED;
            case BOOKED -> next == REVERSED;
            case REVERSED -> false;
        };
    }
}
