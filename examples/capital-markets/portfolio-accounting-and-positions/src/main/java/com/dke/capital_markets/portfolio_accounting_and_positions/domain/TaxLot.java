package com.dke.capital_markets.portfolio_accounting_and_positions.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.time.LocalDate;

/** A quantity bought at one time and one unit cost. Positions are the sum of open lots. */
@Entity
public class TaxLot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String portfolioCode;
    private String symbol;
    private Long openTransactionId;
    private LocalDate openDate;
    @Column(precision = 19, scale = 6)
    private BigDecimal originalQuantity;
    @Column(precision = 19, scale = 6)
    private BigDecimal remainingQuantity;
    @Column(precision = 19, scale = 6)
    private BigDecimal unitCost;

    protected TaxLot() {
    }

    public TaxLot(String portfolioCode, String symbol, Long openTransactionId, LocalDate openDate,
                  BigDecimal quantity, BigDecimal unitCost) {
        this.portfolioCode = portfolioCode;
        this.symbol = symbol;
        this.openTransactionId = openTransactionId;
        this.openDate = openDate;
        this.originalQuantity = quantity;
        this.remainingQuantity = quantity;
        this.unitCost = unitCost;
    }

    /** Takes {@code qty} out of this lot and returns the cost basis relieved. */
    public BigDecimal relieve(BigDecimal qty) {
        if (qty.signum() <= 0 || qty.compareTo(remainingQuantity) > 0) {
            throw new IllegalArgumentException("cannot relieve " + qty + " from lot holding " + remainingQuantity);
        }
        remainingQuantity = remainingQuantity.subtract(qty);
        return qty.multiply(unitCost);
    }

    public boolean isUntouched() {
        return remainingQuantity.compareTo(originalQuantity) == 0;
    }

    /** Closes the lot because its opening BUY was reversed. */
    public void cancel() {
        remainingQuantity = BigDecimal.ZERO;
    }

    public BigDecimal remainingCost() {
        return remainingQuantity.multiply(unitCost);
    }

    public Long getId() { return id; }
    public String getPortfolioCode() { return portfolioCode; }
    public String getSymbol() { return symbol; }
    public Long getOpenTransactionId() { return openTransactionId; }
    public LocalDate getOpenDate() { return openDate; }
    public BigDecimal getOriginalQuantity() { return originalQuantity; }
    public BigDecimal getRemainingQuantity() { return remainingQuantity; }
    public BigDecimal getUnitCost() { return unitCost; }
}
