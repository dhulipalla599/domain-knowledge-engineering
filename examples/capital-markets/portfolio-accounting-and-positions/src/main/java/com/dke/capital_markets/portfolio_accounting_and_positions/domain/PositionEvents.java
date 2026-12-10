package com.dke.capital_markets.portfolio_accounting_and_positions.domain;

import java.math.BigDecimal;

/** Domain events. Each record is named after the Kafka topic it would be published to in production. */
public final class PositionEvents {

    public static final String TRANSACTION_BOOKED = "portfolio.transaction-booked";
    public static final String TRANSACTION_REVERSED = "portfolio.transaction-reversed";
    public static final String POSITION_CHANGED = "portfolio.position-changed";

    private PositionEvents() {
    }

    public record TransactionBooked(long transactionId, String externalId, String portfolioCode, String symbol,
                                    Side side, BigDecimal quantity, BigDecimal realizedPnl) {
    }

    public record TransactionReversed(long transactionId, String externalId, String portfolioCode, String symbol) {
    }

    public record PositionChanged(String portfolioCode, String symbol, BigDecimal quantity, BigDecimal costBasis) {
    }
}
