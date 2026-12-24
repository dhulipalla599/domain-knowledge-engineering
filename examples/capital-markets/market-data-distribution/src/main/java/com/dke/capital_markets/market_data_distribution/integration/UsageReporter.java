package com.dke.capital_markets.market_data_distribution.integration;

import com.dke.capital_markets.market_data_distribution.domain.SubscriberType;
import java.time.YearMonth;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** Port to the usage ledger behind the monthly exchange fee report. */
public interface UsageReporter {

    record BillableUse(YearMonth month, String exchange, String clientId, SubscriberType subscriberType) {
    }

    void report(BillableUse use);

    /** A set, so a client counts once per exchange and month however many quotes they view. */
    @Component
    class InMemory implements UsageReporter {

        private final Set<BillableUse> uses = ConcurrentHashMap.newKeySet();

        @Override
        public void report(BillableUse use) {
            uses.add(use);
        }

        public Set<BillableUse> uses() {
            return Set.copyOf(uses);
        }
    }
}
