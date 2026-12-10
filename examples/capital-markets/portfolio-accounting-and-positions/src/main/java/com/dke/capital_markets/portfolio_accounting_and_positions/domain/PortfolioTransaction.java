package com.dke.capital_markets.portfolio_accounting_and_positions.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** One economic event booked into a portfolio (here: a trade). Immutable once booked, except for reversal. */
@Entity
public class PortfolioTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String externalId;
    private String portfolioCode;
    private String symbol;
    @Enumerated(EnumType.STRING)
    private Side side;
    @Column(precision = 19, scale = 6)
    private BigDecimal quantity;
    @Column(precision = 19, scale = 6)
    private BigDecimal price;
    private LocalDate tradeDate;
    @Enumerated(EnumType.STRING)
    private TransactionStatus status;
    @Column(precision = 19, scale = 2)
    private BigDecimal realizedPnl;
    private Instant bookedAt;

    protected PortfolioTransaction() {
    }

    public PortfolioTransaction(String externalId, String portfolioCode, String symbol, Side side,
                                BigDecimal quantity, BigDecimal price, LocalDate tradeDate) {
        this.externalId = externalId;
        this.portfolioCode = portfolioCode;
        this.symbol = symbol;
        this.side = side;
        this.quantity = quantity;
        this.price = price;
        this.tradeDate = tradeDate;
        this.status = TransactionStatus.PENDING;
    }

    public void book(BigDecimal realizedPnl, Instant at) {
        moveTo(TransactionStatus.BOOKED);
        this.realizedPnl = realizedPnl;
        this.bookedAt = at;
    }

    public void reverse() {
        moveTo(TransactionStatus.REVERSED);
    }

    /** True when a replayed request carries the same economics as this transaction. */
    public boolean sameEconomicsAs(String portfolio, String sym, Side s, BigDecimal qty, BigDecimal px, LocalDate date) {
        return portfolioCode.equals(portfolio) && symbol.equals(sym) && side == s
                && quantity.compareTo(qty) == 0 && price.compareTo(px) == 0 && tradeDate.equals(date);
    }

    private void moveTo(TransactionStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("transaction " + externalId + " cannot move from " + status + " to " + next);
        }
        this.status = next;
    }

    public BigDecimal grossAmount() {
        return quantity.multiply(price);
    }

    public Long getId() { return id; }
    public String getExternalId() { return externalId; }
    public String getPortfolioCode() { return portfolioCode; }
    public String getSymbol() { return symbol; }
    public Side getSide() { return side; }
    public BigDecimal getQuantity() { return quantity; }
    public BigDecimal getPrice() { return price; }
    public LocalDate getTradeDate() { return tradeDate; }
    public TransactionStatus getStatus() { return status; }
    public BigDecimal getRealizedPnl() { return realizedPnl; }
    public Instant getBookedAt() { return bookedAt; }
}
