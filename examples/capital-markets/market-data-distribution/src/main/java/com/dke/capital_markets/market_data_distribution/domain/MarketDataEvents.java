package com.dke.capital_markets.market_data_distribution.domain;

import java.math.BigDecimal;
import java.time.Instant;

/** Domain events. Each record is named after the Kafka topic it would be published to in production. */
public final class MarketDataEvents {

    public static final String QUOTE_UPDATED = "marketdata.quote-updated";
    public static final String GAP_DETECTED = "marketdata.gap-detected";
    public static final String LINE_RECOVERED = "marketdata.line-recovered";
    public static final String QUOTE_ACCESSED = "marketdata.quote-accessed";

    private MarketDataEvents() {
    }

    public record QuoteUpdated(String symbol, long seqNo, BigDecimal bid, BigDecimal ask, Instant exchangeTime) {
    }

    public record GapDetected(String symbol, long fromSeqNo, long toSeqNo) {
    }

    public record LineRecovered(String symbol, long lastSeqNo) {
    }

    public record QuoteAccessed(String clientId, String exchange, SubscriberType subscriberType, String symbol,
                                Instant accessedAt) {
    }
}
