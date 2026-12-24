package com.dke.capital_markets.market_data_distribution.api;

import com.dke.capital_markets.market_data_distribution.api.ApiModels.IngestResponse;
import com.dke.capital_markets.market_data_distribution.api.ApiModels.LineResponse;
import com.dke.capital_markets.market_data_distribution.api.ApiModels.QuoteResponse;
import com.dke.capital_markets.market_data_distribution.api.ApiModels.TickRequest;
import com.dke.capital_markets.market_data_distribution.service.FeedIngestService;
import com.dke.capital_markets.market_data_distribution.service.QuoteService;
import com.dke.capital_markets.market_data_distribution.service.QuoteService.DeliveryMode;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MarketDataController {

    private final FeedIngestService feed;
    private final QuoteService quotes;

    public MarketDataController(FeedIngestService feed, QuoteService quotes) {
        this.feed = feed;
        this.quotes = quotes;
    }

    /** Stand-in for the exchange feed. Duplicates are normal, so they also return 200. */
    @PostMapping("/ticks")
    public IngestResponse ingest(@Valid @RequestBody TickRequest request) {
        return IngestResponse.of(feed.ingest(request.toTick()));
    }

    /** clientId is a parameter only to keep the example simple; in production it comes from the access token. */
    @GetMapping("/quotes/{symbol}")
    public QuoteResponse quote(@PathVariable String symbol, @RequestParam String clientId,
                               @RequestParam(defaultValue = "REAL_TIME") DeliveryMode mode) {
        return QuoteResponse.of(quotes.quote(clientId, symbol, mode));
    }

    @GetMapping("/feed-lines")
    public List<LineResponse> lines() {
        return feed.lines().stream().map(LineResponse::of).toList();
    }

    @PostMapping("/feed-lines/{symbol}/recover")
    public LineResponse recover(@PathVariable String symbol) {
        return LineResponse.of(feed.recover(symbol));
    }

    @PostMapping("/feed-lines/{symbol}/close")
    public LineResponse close(@PathVariable String symbol) {
        return LineResponse.of(feed.close(symbol));
    }
}
