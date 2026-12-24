package com.dke.capital_markets.market_data_distribution.api;

import com.dke.capital_markets.market_data_distribution.domain.FeedLine;
import com.dke.capital_markets.market_data_distribution.domain.IngestOutcome;
import com.dke.capital_markets.market_data_distribution.domain.LineStatus;
import com.dke.capital_markets.market_data_distribution.domain.MarketTick;
import com.dke.capital_markets.market_data_distribution.service.FeedIngestService.IngestResult;
import com.dke.capital_markets.market_data_distribution.service.QuoteService.DeliveryMode;
import com.dke.capital_markets.market_data_distribution.service.QuoteService.QuoteView;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.Instant;

/** Request and response records for the REST API. */
public final class ApiModels {

    private ApiModels() {
    }

    public record TickRequest(@NotBlank String symbol, @Positive long seqNo, @NotNull @Positive BigDecimal bid,
                              @NotNull @Positive BigDecimal ask, @PositiveOrZero long bidSize,
                              @PositiveOrZero long askSize, @NotNull Instant exchangeTime) {
        MarketTick toTick() {
            return new MarketTick(symbol, seqNo, bid, ask, bidSize, askSize, exchangeTime);
        }
    }

    public record IngestResponse(IngestOutcome outcome, String symbol, LineStatus lineStatus, long lastSeqNo) {
        static IngestResponse of(IngestResult r) {
            return new IngestResponse(r.outcome(), r.line().getSymbol(), r.line().getStatus(),
                    r.line().getLastSeqNo());
        }
    }

    public record LineResponse(String symbol, String exchange, LineStatus status, long lastSeqNo) {
        static LineResponse of(FeedLine l) {
            return new LineResponse(l.getSymbol(), l.getExchange(), l.getStatus(), l.getLastSeqNo());
        }
    }

    /** stale = true while the line is GAPPED: the price is the last good one, not necessarily the current one. */
    public record QuoteResponse(String symbol, String exchange, DeliveryMode mode, String bid, String ask,
                                long bidSize, long askSize, long seqNo, Instant exchangeTime, boolean stale) {
        static QuoteResponse of(QuoteView v) {
            MarketTick t = v.tick();
            return new QuoteResponse(t.getSymbol(), v.line().getExchange(), v.mode(), price(t.getBid()),
                    price(t.getAsk()), t.getBidSize(), t.getAskSize(), t.getSeqNo(), t.getExchangeTime(),
                    v.line().getStatus() == LineStatus.GAPPED);
        }
    }

    /** Prices travel as strings so JavaScript clients never round them; at least two decimals are shown. */
    static String price(BigDecimal p) {
        BigDecimal s = p.stripTrailingZeros();
        return (s.scale() < 2 ? s.setScale(2) : s).toPlainString();
    }
}
