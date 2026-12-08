package com.dke.data_engineering.data_lakehouse_and_medallion_architecture;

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
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class LakehouseApiTest {

    @Autowired
    MockMvc mvc;

    private org.springframework.test.web.servlet.ResultActions run(String batchId, String file) throws Exception {
        return mvc.perform(post("/api/pipeline/runs").contentType(MediaType.APPLICATION_JSON)
                .content("{\"batchId\":\"" + batchId + "\",\"sourceFile\":\"" + file + "\"}"));
    }

    @Test
    void happyPathPublishesGoldIncludingLateArrivingDay() throws Exception {
        run("pos-2026-12-07", "pos-2026-12-07.csv")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("GOLD_PUBLISHED"))
                .andExpect(jsonPath("$.bronzeRows").value(12))
                .andExpect(jsonPath("$.silverRows").value(10))
                .andExpect(jsonPath("$.rejectedRows").value(1))
                .andExpect(jsonPath("$.goldRows").value(4));

        mvc.perform(get("/api/gold/daily-store-sales").param("date", "2026-12-07"))
                .andExpect(jsonPath("$[0].storeId").value("ST-101"))
                .andExpect(jsonPath("$[0].netRevenue").value(61.49))
                .andExpect(jsonPath("$[1].netRevenue").value(91.49));
        mvc.perform(get("/api/gold/daily-store-sales").param("date", "2026-12-06"))
                .andExpect(jsonPath("$[0].netRevenue").value(120.48))
                .andExpect(jsonPath("$[0].orderLines").value(3));
    }

    @Test
    void sameBatchTwiceIsRejectedWithConflict() throws Exception {
        run("pos-2026-12-07", "pos-2026-12-07.csv").andExpect(status().isCreated());

        run("pos-2026-12-07", "pos-2026-12-07.csv")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Batch pos-2026-12-07 was already ingested by run 2"));
    }

    @Test
    void dirtyBatchFailsQualityGateAndKeepsBronzeForReplay() throws Exception {
        run("pos-2026-12-08", "pos-2026-12-08-corrupt.csv")
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail", containsString("3 of 8 rows rejected")));

        mvc.perform(get("/api/pipeline/runs/2"))
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.bronzeRows").value(8));
        mvc.perform(get("/api/pipeline/runs/2/rejects"))
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[1].reason").value("UNSUPPORTED_CURRENCY"));
        mvc.perform(get("/api/gold/daily-store-sales").param("date", "2026-12-08"))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void invalidRequestAndMissingFileAreRejected() throws Exception {
        run("b", "../etc/passwd").andExpect(status().isBadRequest());
        run("pos-2020-01-01", "pos-2020-01-01.csv").andExpect(status().isNotFound());
    }
}
