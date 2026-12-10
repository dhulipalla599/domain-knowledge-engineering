package com.dke.capital_markets.portfolio_accounting_and_positions.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.LocalDate;

/** An accounting portfolio. Books are closed (locked) through {@code lockedThrough}. */
@Entity
public class Portfolio {

    @Id
    private String code;
    private String name;
    private String baseCurrency;
    private LocalDate lockedThrough;

    protected Portfolio() {
    }

    public Portfolio(String code, String name, String baseCurrency, LocalDate lockedThrough) {
        this.code = code;
        this.name = name;
        this.baseCurrency = baseCurrency;
        this.lockedThrough = lockedThrough;
    }

    /** A trade date can be booked only after the last closed accounting period. */
    public boolean isOpenFor(LocalDate tradeDate) {
        return lockedThrough == null || tradeDate.isAfter(lockedThrough);
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getBaseCurrency() { return baseCurrency; }
    public LocalDate getLockedThrough() { return lockedThrough; }
}
