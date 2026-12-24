package com.dke.capital_markets.market_data_distribution.integration;

import com.dke.capital_markets.market_data_distribution.domain.MarketTick;
import java.util.List;

/** Port to the exchange's gap-fill service, which resends ticks by sequence range (inclusive). */
public interface RetransmissionClient {

    List<MarketTick> replay(String symbol, long fromSeqNo, long toSeqNo);
}
