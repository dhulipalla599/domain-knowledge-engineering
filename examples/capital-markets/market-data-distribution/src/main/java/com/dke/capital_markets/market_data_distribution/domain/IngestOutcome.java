package com.dke.capital_markets.market_data_distribution.domain;

/** What the feed handler did with a tick. */
public enum IngestOutcome {
    /** Next in sequence: applied to the line and distributed. */
    APPLIED,
    /** Ahead of sequence: stored, but not distributed until the gap is filled. */
    BUFFERED,
    /** Already received (redundant A/B feed or replay): ignored. */
    DUPLICATE
}
