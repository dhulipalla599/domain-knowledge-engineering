package com.dke.capital_markets.market_data_distribution.integration;

import com.dke.capital_markets.market_data_distribution.domain.MarketDataEvents.QuoteUpdated;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** Port to the streaming gateway that pushes quotes to connected clients. */
public interface QuoteBroadcaster {

    void broadcast(QuoteUpdated quote);

    /** Keeps the latest quote per symbol, which is all a slow consumer needs (conflation). */
    @Component
    class InMemory implements QuoteBroadcaster {

        private final Map<String, QuoteUpdated> latest = new ConcurrentHashMap<>();

        @Override
        public void broadcast(QuoteUpdated quote) {
            latest.merge(quote.symbol(), quote, (old, now) -> now.seqNo() > old.seqNo() ? now : old);
        }

        public QuoteUpdated latest(String symbol) {
            return latest.get(symbol);
        }
    }
}
