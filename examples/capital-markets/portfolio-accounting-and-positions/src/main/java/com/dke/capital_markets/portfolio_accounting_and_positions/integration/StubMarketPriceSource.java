package com.dke.capital_markets.portfolio_accounting_and_positions.integration;

import java.math.BigDecimal;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Deterministic prices so valuations in the README and tests are repeatable. */
@Component
public class StubMarketPriceSource implements MarketPriceSource {

    private static final Map<String, BigDecimal> CLOSES = Map.of(
            "ACME", new BigDecimal("48.00"),
            "GLOBX", new BigDecimal("11.75"),
            "NOVA", new BigDecimal("20.00"));

    @Override
    public BigDecimal closingPrice(String symbol) {
        BigDecimal px = CLOSES.get(symbol);
        if (px == null) {
            throw new IllegalArgumentException("no closing price for " + symbol);
        }
        return px;
    }
}
