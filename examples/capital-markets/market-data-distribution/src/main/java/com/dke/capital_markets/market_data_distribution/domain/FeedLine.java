package com.dke.capital_markets.market_data_distribution.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

/** Sequence and health state of the feed for one symbol. Quotes are only distributed in sequence order. */
@Entity
public class FeedLine {

    @Id
    private String symbol;
    private String exchange;
    private int delayMinutes;
    private long lastSeqNo;
    @Enumerated(EnumType.STRING)
    private LineStatus status;

    protected FeedLine() {
    }

    public FeedLine(String symbol, String exchange, int delayMinutes) {
        this.symbol = symbol;
        this.exchange = exchange;
        this.delayMinutes = delayMinutes;
        this.status = LineStatus.PRE_OPEN;
    }

    /** Core sequencing rule: only lastSeqNo + 1 may be applied. */
    public IngestOutcome classify(long seqNo) {
        if (seqNo <= lastSeqNo) {
            return IngestOutcome.DUPLICATE;
        }
        return seqNo == lastSeqNo + 1 ? IngestOutcome.APPLIED : IngestOutcome.BUFFERED;
    }

    public void advanceTo(long seqNo) {
        if (classify(seqNo) != IngestOutcome.APPLIED) {
            throw new IllegalStateException(symbol + " expected sequence " + (lastSeqNo + 1) + " but got " + seqNo);
        }
        lastSeqNo = seqNo;
    }

    /** Moves to the given status; staying in the same status is a no-op. Returns true if it changed. */
    public boolean moveTo(LineStatus next) {
        if (status == next) {
            return false;
        }
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("feed line " + symbol + " cannot move from " + status + " to " + next);
        }
        status = next;
        return true;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getExchange() {
        return exchange;
    }

    public int getDelayMinutes() {
        return delayMinutes;
    }

    public long getLastSeqNo() {
        return lastSeqNo;
    }

    public LineStatus getStatus() {
        return status;
    }
}
