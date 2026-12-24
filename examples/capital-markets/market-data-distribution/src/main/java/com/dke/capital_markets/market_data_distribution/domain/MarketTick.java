package com.dke.capital_markets.market_data_distribution.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;

/** One immutable top-of-book quote as sent by the exchange. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"symbol", "seq_no"}))
public class MarketTick {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String symbol;
    private long seqNo;
    @Column(precision = 18, scale = 6)
    private BigDecimal bid;
    @Column(precision = 18, scale = 6)
    private BigDecimal ask;
    private long bidSize;
    private long askSize;
    private Instant exchangeTime;

    protected MarketTick() {
    }

    public MarketTick(String symbol, long seqNo, BigDecimal bid, BigDecimal ask, long bidSize, long askSize,
                      Instant exchangeTime) {
        this.symbol = symbol;
        this.seqNo = seqNo;
        this.bid = bid;
        this.ask = ask;
        this.bidSize = bidSize;
        this.askSize = askSize;
        this.exchangeTime = exchangeTime;
    }

    /** Bid above ask. A locked quote (bid equal to ask) is allowed. */
    public boolean isCrossed() {
        return bid.compareTo(ask) > 0;
    }

    public String getSymbol() {
        return symbol;
    }

    public long getSeqNo() {
        return seqNo;
    }

    public BigDecimal getBid() {
        return bid;
    }

    public BigDecimal getAsk() {
        return ask;
    }

    public long getBidSize() {
        return bidSize;
    }

    public long getAskSize() {
        return askSize;
    }

    public Instant getExchangeTime() {
        return exchangeTime;
    }
}
