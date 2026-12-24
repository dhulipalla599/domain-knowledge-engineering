package com.dke.capital_markets.market_data_distribution.service;

import com.dke.capital_markets.market_data_distribution.domain.Entitlement;
import com.dke.capital_markets.market_data_distribution.domain.FeedLine;
import com.dke.capital_markets.market_data_distribution.domain.MarketDataEvents.QuoteAccessed;
import com.dke.capital_markets.market_data_distribution.domain.MarketTick;
import com.dke.capital_markets.market_data_distribution.repository.EntitlementRepository;
import com.dke.capital_markets.market_data_distribution.repository.FeedLineRepository;
import com.dke.capital_markets.market_data_distribution.repository.MarketTickRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Serves quotes to clients: real-time only with an active entitlement, otherwise delayed. */
@Service
public class QuoteService {

    public enum DeliveryMode { REAL_TIME, DELAYED }

    public record QuoteView(FeedLine line, MarketTick tick, DeliveryMode mode) {
    }

    private final FeedLineRepository lines;
    private final MarketTickRepository ticks;
    private final EntitlementRepository entitlements;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public QuoteService(FeedLineRepository lines, MarketTickRepository ticks, EntitlementRepository entitlements,
                        ApplicationEventPublisher events, Clock clock) {
        this.lines = lines;
        this.ticks = ticks;
        this.entitlements = entitlements;
        this.events = events;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public QuoteView quote(String clientId, String symbol, DeliveryMode mode) {
        FeedLine line = lines.findById(symbol).orElseThrow(() -> new RuleViolationException(
                "UNKNOWN_SYMBOL", HttpStatus.NOT_FOUND, "no feed line for " + symbol));
        Instant now = clock.instant();
        if (mode == DeliveryMode.DELAYED) {
            Instant cutoff = now.minus(Duration.ofMinutes(line.getDelayMinutes()));
            return view(line, mode, ticks
                    .findFirstBySymbolAndSeqNoLessThanEqualAndExchangeTimeLessThanEqualOrderBySeqNoDesc(
                            symbol, line.getLastSeqNo(), cutoff));
        }
        Entitlement entitlement = requireEntitlement(clientId, line.getExchange());
        QuoteView view = view(line, mode, ticks.findBySymbolAndSeqNo(symbol, line.getLastSeqNo()));
        events.publishEvent(new QuoteAccessed(clientId, line.getExchange(), entitlement.getSubscriberType(),
                symbol, now));
        return view;
    }

    private static QuoteView view(FeedLine line, DeliveryMode mode, Optional<MarketTick> tick) {
        return new QuoteView(line, tick.orElseThrow(() -> new RuleViolationException("NO_QUOTE_AVAILABLE",
                HttpStatus.NOT_FOUND, "no " + mode + " quote for " + line.getSymbol() + " yet")), mode);
    }

    /** Never downgrade silently: a client who asked for real-time must know they did not get it. */
    private Entitlement requireEntitlement(String clientId, String exchange) {
        LocalDate today = LocalDate.now(clock);
        return entitlements.findByClientIdAndExchange(clientId, exchange).stream()
                .filter(e -> e.isActiveOn(today))
                .findFirst()
                .orElseThrow(() -> new RuleViolationException("NOT_ENTITLED", HttpStatus.FORBIDDEN,
                        "client " + clientId + " has no active real-time entitlement for " + exchange
                                + "; request mode=DELAYED instead"));
    }
}
