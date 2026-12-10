package com.dke.capital_markets.portfolio_accounting_and_positions.integration;

import java.math.BigDecimal;

/** Closing prices used to value positions. Production: a market-data vendor feed or the firm's pricing service. */
public interface MarketPriceSource {

    BigDecimal closingPrice(String symbol);
}
