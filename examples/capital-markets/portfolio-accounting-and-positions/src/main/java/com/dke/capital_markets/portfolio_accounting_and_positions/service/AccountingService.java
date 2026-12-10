package com.dke.capital_markets.portfolio_accounting_and_positions.service;

import com.dke.capital_markets.portfolio_accounting_and_positions.domain.Portfolio;
import com.dke.capital_markets.portfolio_accounting_and_positions.domain.PortfolioTransaction;
import com.dke.capital_markets.portfolio_accounting_and_positions.domain.PositionEvents.PositionChanged;
import com.dke.capital_markets.portfolio_accounting_and_positions.domain.PositionEvents.TransactionBooked;
import com.dke.capital_markets.portfolio_accounting_and_positions.domain.PositionEvents.TransactionReversed;
import com.dke.capital_markets.portfolio_accounting_and_positions.domain.Side;
import com.dke.capital_markets.portfolio_accounting_and_positions.domain.TaxLot;
import com.dke.capital_markets.portfolio_accounting_and_positions.integration.MarketPriceSource;
import com.dke.capital_markets.portfolio_accounting_and_positions.repository.PortfolioRepository;
import com.dke.capital_markets.portfolio_accounting_and_positions.repository.TaxLotRepository;
import com.dke.capital_markets.portfolio_accounting_and_positions.repository.TransactionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Books transactions into tax lots (FIFO) and derives positions from the open lots. */
@Service
public class AccountingService {

    public record NewTransaction(String externalId, String portfolioCode, String symbol, Side side,
                                 BigDecimal quantity, BigDecimal price, LocalDate tradeDate) {
    }

    public record Booking(PortfolioTransaction transaction, boolean replay) {
    }

    public record Position(String symbol, BigDecimal quantity, BigDecimal costBasis, BigDecimal averageCost,
                           BigDecimal marketPrice, BigDecimal marketValue, BigDecimal unrealizedPnl) {
    }

    private final PortfolioRepository portfolios;
    private final TransactionRepository transactions;
    private final TaxLotRepository lots;
    private final MarketPriceSource prices;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public AccountingService(PortfolioRepository portfolios, TransactionRepository transactions, TaxLotRepository lots,
                             MarketPriceSource prices, ApplicationEventPublisher events, Clock clock) {
        this.portfolios = portfolios;
        this.transactions = transactions;
        this.lots = lots;
        this.prices = prices;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    public Booking book(NewTransaction in) {
        var existing = transactions.findByExternalId(in.externalId());
        if (existing.isPresent()) {
            PortfolioTransaction tx = existing.get();
            if (!tx.sameEconomicsAs(in.portfolioCode(), in.symbol(), in.side(), in.quantity(), in.price(), in.tradeDate())) {
                throw new RuleViolationException("IDEMPOTENCY_CONFLICT",
                        "externalId " + in.externalId() + " was already booked with different details");
            }
            return new Booking(tx, true);
        }
        Portfolio portfolio = portfolio(in.portfolioCode());
        if (!portfolio.isOpenFor(in.tradeDate())) {
            throw new RuleViolationException("PERIOD_CLOSED", "books for " + portfolio.getCode()
                    + " are closed through " + portfolio.getLockedThrough() + "; trade date " + in.tradeDate());
        }
        PortfolioTransaction tx = transactions.save(new PortfolioTransaction(in.externalId(), in.portfolioCode(),
                in.symbol(), in.side(), in.quantity(), in.price(), in.tradeDate()));

        BigDecimal realized;
        if (in.side() == Side.BUY) {
            lots.save(new TaxLot(in.portfolioCode(), in.symbol(), tx.getId(), in.tradeDate(), in.quantity(), in.price()));
            realized = BigDecimal.ZERO.setScale(2);
        } else {
            realized = relieveFifo(lots.findOpenLotsForUpdate(in.portfolioCode(), in.symbol()), tx);
        }
        tx.book(realized, clock.instant());

        events.publishEvent(new TransactionBooked(tx.getId(), tx.getExternalId(), tx.getPortfolioCode(),
                tx.getSymbol(), tx.getSide(), tx.getQuantity(), realized));
        publishPositionChanged(in.portfolioCode(), in.symbol());
        return new Booking(tx, false);
    }

    /**
     * Core rule: a SELL relieves the oldest open lots first (FIFO) and may never take the holding below zero.
     * Returns realized P&L = proceeds - cost of the lots relieved, rounded to cents.
     */
    static BigDecimal relieveFifo(List<TaxLot> openLots, PortfolioTransaction sell) {
        BigDecimal held = openLots.stream().map(TaxLot::getRemainingQuantity).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (held.compareTo(sell.getQuantity()) < 0) {
            throw new RuleViolationException("INSUFFICIENT_POSITION", "cannot sell "
                    + sell.getQuantity().stripTrailingZeros().toPlainString() + " " + sell.getSymbol()
                    + "; only " + held.stripTrailingZeros().toPlainString() + " held");
        }
        BigDecimal toRelieve = sell.getQuantity();
        BigDecimal relievedCost = BigDecimal.ZERO;
        for (TaxLot lot : openLots) {
            if (toRelieve.signum() == 0) {
                break;
            }
            BigDecimal take = toRelieve.min(lot.getRemainingQuantity());
            relievedCost = relievedCost.add(lot.relieve(take));
            toRelieve = toRelieve.subtract(take);
        }
        return sell.grossAmount().subtract(relievedCost).setScale(2, RoundingMode.HALF_EVEN);
    }

    /** Reverses a BUY whose lot has not been sold from. Booked rows are never deleted. */
    @Transactional
    public PortfolioTransaction reverse(long transactionId) {
        PortfolioTransaction tx = transactions.findById(transactionId)
                .orElseThrow(() -> new NotFoundException("transaction " + transactionId));
        if (tx.getSide() == Side.SELL) {
            throw new RuleViolationException("SELL_REVERSAL_UNSUPPORTED",
                    "reversing a SELL must reinstate relieved lots; not supported in this example");
        }
        tx.reverse(); // BOOKED -> REVERSED, 409 if already reversed; rolled back if the lot check fails
        TaxLot lot = lots.findByOpenTransactionId(tx.getId())
                .orElseThrow(() -> new NotFoundException("lot for transaction " + transactionId));
        if (!lot.isUntouched()) {
            throw new RuleViolationException("LOT_ALREADY_RELIEVED",
                    "lot opened by " + tx.getExternalId() + " has been partly sold; reverse the later sells first");
        }
        lot.cancel();
        events.publishEvent(new TransactionReversed(tx.getId(), tx.getExternalId(), tx.getPortfolioCode(), tx.getSymbol()));
        publishPositionChanged(tx.getPortfolioCode(), tx.getSymbol());
        return tx;
    }

    @Transactional(readOnly = true)
    public List<Position> positions(String portfolioCode) {
        portfolio(portfolioCode);
        Map<String, List<TaxLot>> bySymbol = lots.findOpenLots(portfolioCode).stream()
                .collect(Collectors.groupingBy(TaxLot::getSymbol, TreeMap::new, Collectors.toList()));
        return bySymbol.entrySet().stream().map(e -> toPosition(e.getKey(), e.getValue())).toList();
    }

    @Transactional(readOnly = true)
    public List<TaxLot> openLots(String portfolioCode) {
        portfolio(portfolioCode);
        return lots.findOpenLots(portfolioCode);
    }

    @Transactional(readOnly = true)
    public List<PortfolioTransaction> transactions(String portfolioCode) {
        portfolio(portfolioCode);
        return transactions.findByPortfolioCodeOrderByIdAsc(portfolioCode);
    }

    private Position toPosition(String symbol, List<TaxLot> open) {
        BigDecimal qty = open.stream().map(TaxLot::getRemainingQuantity).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cost = open.stream().map(TaxLot::remainingCost).reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_EVEN);
        BigDecimal avg = cost.divide(qty, 4, RoundingMode.HALF_EVEN);
        BigDecimal px = prices.closingPrice(symbol);
        BigDecimal mv = qty.multiply(px).setScale(2, RoundingMode.HALF_EVEN);
        return new Position(symbol, qty, cost, avg, px, mv, mv.subtract(cost));
    }

    private void publishPositionChanged(String portfolioCode, String symbol) {
        List<TaxLot> open = lots.findOpenLots(portfolioCode).stream().filter(l -> l.getSymbol().equals(symbol)).toList();
        BigDecimal qty = open.stream().map(TaxLot::getRemainingQuantity).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cost = open.stream().map(TaxLot::remainingCost).reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_EVEN);
        events.publishEvent(new PositionChanged(portfolioCode, symbol, qty, cost));
    }

    private Portfolio portfolio(String code) {
        return portfolios.findById(code).orElseThrow(() -> new NotFoundException("portfolio " + code));
    }
}
