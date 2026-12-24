package com.dke.capital_markets.market_data_distribution.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dke.capital_markets.market_data_distribution.integration.QuoteBroadcaster;
import com.dke.capital_markets.market_data_distribution.integration.UsageReporter;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Runs against the seeded NORTHX lines (ACME is LIVE at sequence 3). */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class MarketDataApiTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    QuoteBroadcaster.InMemory broadcaster;
    @Autowired
    UsageReporter.InMemory usage;

    private ResultActions tick(long seqNo, String bid, String ask) throws Exception {
        return mvc.perform(post("/api/ticks").contentType(MediaType.APPLICATION_JSON).content("""
                {"symbol":"ACME","seqNo":%d,"bid":%s,"ask":%s,"bidSize":100,"askSize":100,"exchangeTime":"%s"}
                """.formatted(seqNo, bid, ask, Instant.now())));
    }

    private ResultActions quote(String clientId, String mode) throws Exception {
        return mvc.perform(get("/api/quotes/ACME").param("clientId", clientId).param("mode", mode));
    }

    @Test
    void nextTickIsAppliedAndServedToAnEntitledClientWhoIsBilledOnce() throws Exception {
        tick(4, "48.20", "48.22").andExpect(status().isOk())
                .andExpect(jsonPath("$.outcome").value("APPLIED"))
                .andExpect(jsonPath("$.lastSeqNo").value(4));
        tick(4, "48.20", "48.22").andExpect(status().isOk())
                .andExpect(jsonPath("$.outcome").value("DUPLICATE"));
        for (int i = 0; i < 2; i++) {
            quote("CUST-100", "REAL_TIME").andExpect(status().isOk())
                    .andExpect(jsonPath("$.bid").value("48.20"))
                    .andExpect(jsonPath("$.stale").value(false));
        }
        assertThat(broadcaster.latest("ACME").seqNo()).isEqualTo(4);
        assertThat(usage.uses()).hasSize(1);
    }

    @Test
    void realTimeWithoutAnActiveEntitlementIsForbiddenButDelayedWorks() throws Exception {
        quote("CUST-200", "REAL_TIME").andExpect(status().isForbidden())
                .andExpect(jsonPath("$.rule").value("NOT_ENTITLED"));
        quote("CUST-200", "DELAYED").andExpect(status().isOk())
                .andExpect(jsonPath("$.seqNo").value(2))
                .andExpect(jsonPath("$.bid").value("48.00"));
        assertThat(usage.uses()).isEmpty();
    }

    @Test
    void crossedQuoteIsRejectedAndNothingIsDistributed() throws Exception {
        tick(4, "48.30", "48.20").andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.rule").value("CROSSED_QUOTE"));
        assertThat(broadcaster.latest("ACME")).isNull();
        quote("CUST-100", "REAL_TIME").andExpect(jsonPath("$.seqNo").value(3));
    }

    @Test
    void gapHoldsBackQuotesUntilRecovered() throws Exception {
        tick(6, "48.40", "48.42").andExpect(jsonPath("$.outcome").value("BUFFERED"))
                .andExpect(jsonPath("$.lineStatus").value("GAPPED"));
        tick(9, "48.50", "48.52").andExpect(jsonPath("$.outcome").value("BUFFERED"));
        quote("CUST-100", "REAL_TIME").andExpect(jsonPath("$.seqNo").value(3))
                .andExpect(jsonPath("$.stale").value(true));
        mvc.perform(post("/api/feed-lines/ACME/close")).andExpect(status().isConflict());
        assertThat(broadcaster.latest("ACME")).isNull();

        mvc.perform(post("/api/feed-lines/ACME/recover")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LIVE"))
                .andExpect(jsonPath("$.lastSeqNo").value(9));
        assertThat(broadcaster.latest("ACME").seqNo()).isEqualTo(9);
        mvc.perform(post("/api/feed-lines/ACME/recover")).andExpect(status().isConflict());
    }

    @Test
    void lateTickFillsTheGapWithoutARetransmission() throws Exception {
        tick(5, "48.40", "48.42").andExpect(jsonPath("$.outcome").value("BUFFERED"));
        tick(4, "48.30", "48.32").andExpect(jsonPath("$.outcome").value("APPLIED"))
                .andExpect(jsonPath("$.lineStatus").value("LIVE"))
                .andExpect(jsonPath("$.lastSeqNo").value(5));
        assertThat(broadcaster.latest("ACME").seqNo()).isEqualTo(5);
    }

    @Test
    void closedLineRejectsNewTicks() throws Exception {
        mvc.perform(post("/api/feed-lines/ACME/close")).andExpect(status().isOk());
        tick(4, "48.20", "48.22").andExpect(status().isConflict())
                .andExpect(jsonPath("$.rule").value("LINE_CLOSED"));
    }
}
