package com.dke.capital_markets.market_data_distribution.integration;

import com.dke.capital_markets.market_data_distribution.domain.MarketDataEvents;
import com.dke.capital_markets.market_data_distribution.domain.MarketDataEvents.GapDetected;
import com.dke.capital_markets.market_data_distribution.domain.MarketDataEvents.LineRecovered;
import com.dke.capital_markets.market_data_distribution.domain.MarketDataEvents.QuoteAccessed;
import com.dke.capital_markets.market_data_distribution.domain.MarketDataEvents.QuoteUpdated;
import com.dke.capital_markets.market_data_distribution.integration.UsageReporter.BillableUse;
import java.time.YearMonth;
import java.time.ZoneOffset;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** In-process stand-ins for Kafka consumers of the marketdata.* topics. */
@Component
public class MarketDataListeners {

    private static final Logger log = LoggerFactory.getLogger(MarketDataListeners.class);

    private final QuoteBroadcaster broadcaster;
    private final UsageReporter usage;

    public MarketDataListeners(QuoteBroadcaster broadcaster, UsageReporter usage) {
        this.broadcaster = broadcaster;
        this.usage = usage;
    }

    @EventListener
    public void onQuoteUpdated(QuoteUpdated e) {
        log.info("[{}] {} #{} {} / {}", MarketDataEvents.QUOTE_UPDATED, e.symbol(), e.seqNo(), e.bid(), e.ask());
        broadcaster.broadcast(e);
    }

    @EventListener
    public void onGapDetected(GapDetected e) {
        log.warn("[{}] {} missing {}..{}", MarketDataEvents.GAP_DETECTED, e.symbol(), e.fromSeqNo(), e.toSeqNo());
    }

    @EventListener
    public void onLineRecovered(LineRecovered e) {
        log.info("[{}] {} live again at #{}", MarketDataEvents.LINE_RECOVERED, e.symbol(), e.lastSeqNo());
    }

    @EventListener
    public void onQuoteAccessed(QuoteAccessed e) {
        log.info("[{}] {} viewed {}", MarketDataEvents.QUOTE_ACCESSED, e.clientId(), e.symbol());
        usage.report(new BillableUse(YearMonth.from(e.accessedAt().atZone(ZoneOffset.UTC)), e.exchange(),
                e.clientId(), e.subscriberType()));
    }
}
