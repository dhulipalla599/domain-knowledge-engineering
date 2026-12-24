package com.dke.capital_markets.market_data_distribution.service;

import com.dke.capital_markets.market_data_distribution.domain.FeedLine;
import com.dke.capital_markets.market_data_distribution.domain.IngestOutcome;
import com.dke.capital_markets.market_data_distribution.domain.LineStatus;
import com.dke.capital_markets.market_data_distribution.domain.MarketDataEvents.GapDetected;
import com.dke.capital_markets.market_data_distribution.domain.MarketDataEvents.LineRecovered;
import com.dke.capital_markets.market_data_distribution.domain.MarketDataEvents.QuoteUpdated;
import com.dke.capital_markets.market_data_distribution.domain.MarketTick;
import com.dke.capital_markets.market_data_distribution.integration.RetransmissionClient;
import com.dke.capital_markets.market_data_distribution.repository.FeedLineRepository;
import com.dke.capital_markets.market_data_distribution.repository.MarketTickRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Feed handler: turns an unreliable stream of exchange ticks into an ordered, gap-free stream of quotes. */
@Service
public class FeedIngestService {

    public record IngestResult(IngestOutcome outcome, FeedLine line) {
    }

    private final FeedLineRepository lines;
    private final MarketTickRepository ticks;
    private final RetransmissionClient retransmission;
    private final ApplicationEventPublisher events;

    public FeedIngestService(FeedLineRepository lines, MarketTickRepository ticks,
                             RetransmissionClient retransmission, ApplicationEventPublisher events) {
        this.lines = lines;
        this.ticks = ticks;
        this.retransmission = retransmission;
        this.events = events;
    }

    @Transactional
    public IngestResult ingest(MarketTick tick) {
        FeedLine line = lockLine(tick.getSymbol());
        IngestOutcome outcome = line.classify(tick.getSeqNo());
        if (outcome == IngestOutcome.DUPLICATE
                || ticks.findBySymbolAndSeqNo(tick.getSymbol(), tick.getSeqNo()).isPresent()) {
            return new IngestResult(IngestOutcome.DUPLICATE, line);
        }
        if (line.getStatus() == LineStatus.CLOSED) {
            throw new RuleViolationException("LINE_CLOSED", HttpStatus.CONFLICT,
                    "feed line " + line.getSymbol() + " is closed for the day");
        }
        store(tick);
        if (outcome == IngestOutcome.BUFFERED) {
            if (line.moveTo(LineStatus.GAPPED)) {
                events.publishEvent(new GapDetected(line.getSymbol(), line.getLastSeqNo() + 1, tick.getSeqNo() - 1));
            }
            return new IngestResult(outcome, line);
        }
        distributeReadyTicks(line);
        return new IngestResult(outcome, line);
    }

    /** Asks the exchange to resend every missing tick, then distributes the latest quote. */
    @Transactional
    public FeedLine recover(String symbol) {
        FeedLine line = lockLine(symbol);
        if (line.getStatus() != LineStatus.GAPPED) {
            throw new IllegalStateException("feed line " + symbol + " is " + line.getStatus() + "; nothing to recover");
        }
        Optional<MarketTick> buffered = firstBuffered(line);
        while (buffered.isPresent()) {
            List<MarketTick> missing =
                    retransmission.replay(symbol, line.getLastSeqNo() + 1, buffered.get().getSeqNo() - 1);
            missing.forEach(this::store);
            distributeReadyTicks(line);
            buffered = firstBuffered(line);
        }
        return line;
    }

    @Transactional
    public FeedLine close(String symbol) {
        FeedLine line = lockLine(symbol);
        if (!line.moveTo(LineStatus.CLOSED)) {
            throw new IllegalStateException("feed line " + symbol + " is already CLOSED");
        }
        return line;
    }

    @Transactional(readOnly = true)
    public List<FeedLine> lines() {
        return lines.findAll();
    }

    /** Applies stored ticks while they are contiguous, then distributes only the newest one (conflation). */
    private void distributeReadyTicks(FeedLine line) {
        MarketTick latest = null;
        Optional<MarketTick> next = ticks.findBySymbolAndSeqNo(line.getSymbol(), line.getLastSeqNo() + 1);
        while (next.isPresent()) {
            latest = next.get();
            line.advanceTo(latest.getSeqNo());
            next = ticks.findBySymbolAndSeqNo(line.getSymbol(), line.getLastSeqNo() + 1);
        }
        if (latest == null) {
            throw new IllegalStateException("retransmission did not fill the gap on " + line.getSymbol());
        }
        if (firstBuffered(line).isPresent()) {
            return;   // another gap further on: stay GAPPED and keep quiet
        }
        boolean recovered = line.getStatus() == LineStatus.GAPPED;
        line.moveTo(LineStatus.LIVE);
        if (recovered) {
            events.publishEvent(new LineRecovered(line.getSymbol(), line.getLastSeqNo()));
        }
        events.publishEvent(new QuoteUpdated(latest.getSymbol(), latest.getSeqNo(), latest.getBid(), latest.getAsk(),
                latest.getExchangeTime()));
    }

    private void store(MarketTick tick) {
        if (tick.isCrossed()) {
            throw new RuleViolationException("CROSSED_QUOTE", HttpStatus.UNPROCESSABLE_ENTITY,
                    "bid " + tick.getBid() + " is above ask " + tick.getAsk() + " for " + tick.getSymbol()
                            + " sequence " + tick.getSeqNo());
        }
        ticks.save(tick);
    }

    private Optional<MarketTick> firstBuffered(FeedLine line) {
        return ticks.findFirstBySymbolAndSeqNoGreaterThanOrderBySeqNo(line.getSymbol(), line.getLastSeqNo());
    }

    private FeedLine lockLine(String symbol) {
        return lines.findForUpdate(symbol).orElseThrow(() -> new RuleViolationException(
                "UNKNOWN_SYMBOL", HttpStatus.NOT_FOUND, "no feed line for " + symbol));
    }
}
