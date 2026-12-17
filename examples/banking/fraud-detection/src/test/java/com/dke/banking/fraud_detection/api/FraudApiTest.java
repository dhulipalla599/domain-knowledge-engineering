package com.dke.banking.fraud_detection.api;

import com.dke.banking.fraud_detection.integration.InMemoryCardControlGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class FraudApiTest {

    private static final String SEEDED_ALERT = "b3e9d4a1-0000-4000-8000-000000000001";

    @Autowired
    MockMvc mvc;
    @Autowired
    InMemoryCardControlGateway cardControl;

    private static String tx(String id, String amount, String country, String device) {
        return """
                {"transactionId":"%s","customerId":"C-1001","amount":%s,"currency":"USD",
                 "merchantName":"Northwind Electronics","mcc":"5732","country":"%s","deviceId":"%s",
                 "occurredAt":"2026-12-17T14:05:00Z"}""".formatted(id, amount, country, device);
    }

    @Test
    void everydayPaymentIsAllowedAndRetryReturnsSameAnswer() throws Exception {
        String body = tx("TXN-T-1", "42.50", "US", "dev-asha-iphone");
        for (int i = 0; i < 2; i++) {
            mvc.perform(post("/api/screenings").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.decision").value("ALLOW"))
                    .andExpect(jsonPath("$.riskScore").value(5));
        }
        mvc.perform(get("/api/alerts")).andExpect(jsonPath("$.length()").value(1)); // only the seeded one
    }

    @Test
    void riskyPaymentIsBlockedAndOpensAnAlert() throws Exception {
        mvc.perform(post("/api/screenings").contentType(MediaType.APPLICATION_JSON)
                        .content(tx("TXN-T-2", "1250.00", "PT", "dev-new-laptop")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("BLOCK"))
                .andExpect(jsonPath("$.riskScore").value(80))
                .andExpect(jsonPath("$.reasons[0]").value("AMOUNT_SPIKE"));
        mvc.perform(get("/api/alerts")).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void reusedTransactionIdWithDifferentAmountIsConflict() throws Exception {
        mvc.perform(post("/api/screenings").contentType(MediaType.APPLICATION_JSON)
                .content(tx("TXN-T-3", "42.50", "US", "dev-asha-iphone"))).andExpect(status().isOk());
        mvc.perform(post("/api/screenings").contentType(MediaType.APPLICATION_JSON)
                        .content(tx("TXN-T-3", "99.00", "US", "dev-asha-iphone")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Transaction TXN-T-3 was already screened with different details"));
    }

    @Test
    void invalidAmountIsBadRequest() throws Exception {
        mvc.perform(post("/api/screenings").contentType(MediaType.APPLICATION_JSON)
                        .content(tx("TXN-T-4", "-5.00", "US", "dev-asha-iphone")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void confirmedFraudBlocksTheCard() throws Exception {
        mvc.perform(post("/api/alerts/" + SEEDED_ALERT + "/assign").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"analyst\":\"r.mendes\"}"))
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));
        mvc.perform(post("/api/alerts/" + SEEDED_ALERT + "/resolve").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"outcome\":\"CONFIRMED_FRAUD\",\"analyst\":\"r.mendes\",\"note\":\"Customer denies the crypto purchase\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED_FRAUD"));
        mvc.perform(get("/api/customers/C-1002")).andExpect(jsonPath("$.cardBlocked").value(true));
        assertThat(cardControl.isBlocked("C-1002")).isTrue();
    }

    @Test
    void onlyTheAssignedAnalystMayResolve() throws Exception {
        mvc.perform(post("/api/alerts/" + SEEDED_ALERT + "/assign").contentType(MediaType.APPLICATION_JSON)
                .content("{\"analyst\":\"r.mendes\"}"));
        mvc.perform(post("/api/alerts/" + SEEDED_ALERT + "/resolve").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"outcome\":\"FALSE_POSITIVE\",\"analyst\":\"j.doyle\",\"note\":\"Looks fine to me\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void resolvingAnUnassignedAlertIsIllegalTransition() throws Exception {
        mvc.perform(post("/api/alerts/" + SEEDED_ALERT + "/resolve").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"outcome\":\"FALSE_POSITIVE\",\"analyst\":\"r.mendes\",\"note\":\"Customer confirmed it\"}"))
                .andExpect(status().isConflict());
    }
}
