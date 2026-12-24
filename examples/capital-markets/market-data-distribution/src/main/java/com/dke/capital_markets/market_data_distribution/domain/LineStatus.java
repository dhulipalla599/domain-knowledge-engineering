package com.dke.capital_markets.market_data_distribution.domain;

/** Lifecycle of one feed line during a trading day. */
public enum LineStatus {
    PRE_OPEN, LIVE, GAPPED, CLOSED;

    public boolean canMoveTo(LineStatus next) {
        return switch (this) {
            case PRE_OPEN -> next == LIVE || next == GAPPED;
            case LIVE -> next == GAPPED || next == CLOSED;
            case GAPPED -> next == LIVE;   // must recover first, or the closing quote may be wrong
            case CLOSED -> false;
        };
    }
}
