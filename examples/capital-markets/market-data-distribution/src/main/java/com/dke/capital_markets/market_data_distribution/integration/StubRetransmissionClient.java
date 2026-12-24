package com.dke.capital_markets.market_data_distribution.integration;

import com.dke.capital_markets.market_data_distribution.domain.MarketTick;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.stream.LongStream;
import org.springframework.stereotype.Component;

/** Deterministic prices: bid 48.00 plus one cent per sequence number, three cents wide. */
@Component
public class StubRetransmissionClient implements RetransmissionClient {

    private final Clock clock;

    public StubRetransmissionClient(Clock clock) {
        this.clock = clock;
    }

    @Override
    public List<MarketTick> replay(String symbol, long fromSeqNo, long toSeqNo) {
        Instant now = clock.instant();   // a real gap-fill carries the original exchange timestamps
        return LongStream.rangeClosed(fromSeqNo, toSeqNo)
                .mapToObj(seq -> {
                    BigDecimal bid = new BigDecimal("48.00").add(BigDecimal.valueOf(seq, 2));
                    return new MarketTick(symbol, seq, bid, bid.add(new BigDecimal("0.03")), 100, 100, now);
                })
                .toList();
    }
}
