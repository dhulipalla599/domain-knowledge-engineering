package com.dke.capital_markets.portfolio_accounting_and_positions.integration;

import com.dke.capital_markets.portfolio_accounting_and_positions.domain.PositionEvents;
import com.dke.capital_markets.portfolio_accounting_and_positions.domain.PositionEvents.PositionChanged;
import com.dke.capital_markets.portfolio_accounting_and_positions.domain.PositionEvents.TransactionBooked;
import com.dke.capital_markets.portfolio_accounting_and_positions.domain.PositionEvents.TransactionReversed;
import com.dke.capital_markets.portfolio_accounting_and_positions.integration.GeneralLedgerGateway.Journal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** In-process stand-ins for Kafka consumers of the portfolio.* topics. */
@Component
public class PositionEventListeners {

    private static final Logger log = LoggerFactory.getLogger(PositionEventListeners.class);
    private final GeneralLedgerGateway ledger;

    public PositionEventListeners(GeneralLedgerGateway ledger) {
        this.ledger = ledger;
    }

    /** GL consumer: only sells produce realized P&L to post. */
    @EventListener
    public void onTransactionBooked(TransactionBooked e) {
        log.info("[{}] {} {} {} {}", PositionEvents.TRANSACTION_BOOKED, e.externalId(), e.side(), e.quantity(), e.symbol());
        if (e.realizedPnl().signum() != 0) {
            ledger.post(new Journal(e.portfolioCode(), e.externalId(), "REALIZED_GAIN_LOSS", e.realizedPnl()));
        }
    }

    @EventListener
    public void onTransactionReversed(TransactionReversed e) {
        log.info("[{}] {} reversed", PositionEvents.TRANSACTION_REVERSED, e.externalId());
    }

    /** Stand-in for the risk / client-portal consumers that cache current holdings. */
    @EventListener
    public void onPositionChanged(PositionChanged e) {
        log.info("[{}] {} {} qty={} cost={}", PositionEvents.POSITION_CHANGED, e.portfolioCode(), e.symbol(),
                e.quantity(), e.costBasis());
    }
}
