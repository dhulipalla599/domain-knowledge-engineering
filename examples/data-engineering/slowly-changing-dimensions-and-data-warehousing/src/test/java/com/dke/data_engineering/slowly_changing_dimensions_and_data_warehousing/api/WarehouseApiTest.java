package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.api;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** Each test starts from data.sql and rolls back. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class WarehouseApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void loadVersionsTheCustomerAndLinksEachSaleToTheRightVersion() throws Exception {
        load("2026-12-21").andExpect(status().isCreated())
                .andExpect(jsonPath("$.customersInserted").value(1))
                .andExpect(jsonPath("$.customersVersioned").value(1))
                .andExpect(jsonPath("$.customersCorrected").value(1))
                .andExpect(jsonPath("$.customersInferred").value(1))
                .andExpect(jsonPath("$.salesLoaded").value(4))
                .andExpect(jsonPath("$.salesSkipped").value(1));

        mvc.perform(get("/api/customers/C-1001").param("asOf", "2026-12-20"))
                .andExpect(jsonPath("$.region").value("North"));
        mvc.perform(get("/api/customers/C-1001").param("asOf", "2026-12-21"))
                .andExpect(jsonPath("$.region").value("South"));

        // S-9001 arrived late, but was sold while Priya still lived in North.
        expectRevenue("AS_SOLD", "North", 320.00);
        expectRevenue("AS_SOLD", "South", 125.50);
        expectRevenue("CURRENT", "South", 445.50);
    }

    @Test
    void placeholderIsCompletedByTheNextLoad() throws Exception {
        load("2026-12-21");
        mvc.perform(get("/api/customers/C-1999/history"))
                .andExpect(jsonPath("$[0].status").value("INFERRED"));

        load("2026-12-22").andExpect(jsonPath("$.customersCompleted").value(1));
        mvc.perform(get("/api/customers/C-1999/history"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("CURRENT"));
        expectRevenue("AS_SOLD", "West", 150.00);
    }

    @Test
    void repeatedAndOutOfOrderLoadsAreRejected() throws Exception {
        load("2026-12-22").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail", containsString("expected 2026-12-21")));
        load("2026-12-21").andExpect(status().isCreated());
        load("2026-12-21").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("2026-12-21 is already loaded"));
    }

    @Test
    void duplicateBusinessKeyInTheExtractIsRejected() throws Exception {
        load("2026-12-21");
        load("2026-12-22");
        load("2026-12-23").andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail", containsString("C-1002 appears more than once")));
        mvc.perform(get("/api/customers/C-1002/history")).andExpect(jsonPath("$.length()").value(2));
    }

    private ResultActions load(String businessDate) throws Exception {
        return mvc.perform(post("/api/loads").contentType(MediaType.APPLICATION_JSON)
                .content("{\"businessDate\":\"" + businessDate + "\"}"));
    }

    private void expectRevenue(String view, String region, double revenue) throws Exception {
        mvc.perform(get("/api/reports/revenue-by-region").param("view", view))
                .andExpect(jsonPath("$[?(@.region == '" + region + "')].revenue").value(revenue));
    }
}
