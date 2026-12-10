package com.dke.capital_markets.portfolio_accounting_and_positions.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dke.capital_markets.portfolio_accounting_and_positions.integration.GeneralLedgerGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/** Runs against the seeded HV-1001 portfolio (ACME lots 70 @ 40.00 and 50 @ 46.00, books closed through 30 Nov). */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PositionApiTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    GeneralLedgerGateway ledger;

    private static String tx(String id, String side, int qty, String price, String date) {
        return "{\"externalId\":\"" + id + "\",\"portfolioCode\":\"HV-1001\",\"symbol\":\"ACME\",\"side\":\"" + side
                + "\",\"quantity\":" + qty + ",\"price\":" + price + ",\"tradeDate\":\"" + date + "\"}";
    }

    @Test
    void seededPositionsAreValuedFromOpenLots() throws Exception {
        mvc.perform(get("/api/portfolios/HV-1001/positions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].symbol").value("ACME"))
                .andExpect(jsonPath("$[0].quantity").value(120))
                .andExpect(jsonPath("$[0].costBasis").value(5100.00))
                .andExpect(jsonPath("$[0].unrealizedPnl").value(660.00))
                .andExpect(jsonPath("$[1].symbol").value("GLOBX"))
                .andExpect(jsonPath("$[1].unrealizedPnl").value(-150.00));
    }

    @Test
    void sellIsBookedFifoAndReplayIsIdempotent() throws Exception {
        String body = tx("OMS-9001", "SELL", 90, "50.00", "2026-12-09");
        mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("BOOKED"))
                .andExpect(jsonPath("$.realizedPnl").value(780.00));
        mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        mvc.perform(get("/api/portfolios/HV-1001/lots"))
                .andExpect(jsonPath("$[0].remainingQuantity").value(30))
                .andExpect(jsonPath("$[0].unitCost").value(46));
        assertThat(ledger.postings()).hasSize(1);
    }

    @Test
    void oversellIsRejectedWith422() throws Exception {
        mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON)
                        .content(tx("OMS-9002", "SELL", 500, "50.00", "2026-12-09")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.rule").value("INSUFFICIENT_POSITION"))
                .andExpect(jsonPath("$.detail").value("cannot sell 500 ACME; only 120 held"));
    }

    @Test
    void tradeDateInClosedPeriodIsRejectedWith422() throws Exception {
        mvc.perform(post("/api/transactions").contentType(MediaType.APPLICATION_JSON)
                        .content(tx("OMS-9003", "BUY", 10, "45.00", "2026-11-28")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.rule").value("PERIOD_CLOSED"));
    }

    @Test
    void reversingAPartlySoldLotIsRejectedButAnUntouchedBuyReverses() throws Exception {
        mvc.perform(post("/api/transactions/1/reverse"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.rule").value("LOT_ALREADY_RELIEVED"));
        mvc.perform(post("/api/transactions/3/reverse"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REVERSED"));
        mvc.perform(post("/api/transactions/3/reverse"))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/portfolios/HV-1001/positions"))
                .andExpect(jsonPath("$.length()").value(1));
    }
}
