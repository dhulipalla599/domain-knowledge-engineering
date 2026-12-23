package com.dke.insurance.claims_fraud_detection.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dke.insurance.claims_fraud_detection.integration.InMemoryPaymentHoldGateway;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class FraudScreeningApiTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    InMemoryPaymentHoldGateway payments;

    private ResultActions postJson(String path, String body) throws Exception {
        return mvc.perform(post("/api/fraud-screenings" + path).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String claim(String number, String account, String inception, String lossDate, int amount) {
        return """
                {"claimNumber":"%s","claimVersion":1,"claimantId":"C-%s","payoutAccountToken":"%s",
                 "policyInception":"%s","lossDate":"%s","reportedOn":"2026-12-04",
                 "claimedAmount":%d,"insuredValue":10000,"claimsLast12Months":0}"""
                .formatted(number, number, account, inception, lossDate, amount);
    }

    /** Screens a claim that shares its payout account with seeded claims, and returns "/{id}". */
    private String referredClaim(String number, int amount, int expectedScore) throws Exception {
        String created = postJson("", claim(number, "acct-tok-7781", "2026-11-20", "2026-12-02", amount))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REFERRED"))
                .andExpect(jsonPath("$.score").value(expectedScore))
                .andExpect(jsonPath("$.indicators[1].code").value("SHARED_PAYOUT_ACCOUNT"))
                .andReturn().getResponse().getContentAsString();
        assertThat(payments.isHeld(number)).isTrue();
        return "/" + JsonPath.read(created, "$.id");
    }

    @Test
    void ordinaryClaimIsClearedWithoutAHold() throws Exception {
        String body = claim("CLM-9001", "acct-clean", "2024-03-01", "2026-12-02", 1800);
        postJson("", body).andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CLEARED"))
                .andExpect(jsonPath("$.score").value(0));
        postJson("", body).andExpect(status().isOk());
        assertThat(payments.isHeld("CLM-9001")).isFalse();
    }

    @Test
    void suspiciousClaimIsHeldInvestigatedAndConfirmedByTwoPeople() throws Exception {
        String id = referredClaim("CLM-9002", 9200, 85);

        // Rule violation: nobody has been assigned yet
        postJson(id + "/outcome", """
                {"outcome":"CLEARED","investigatorId":"siu-04"}""")
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("ILLEGAL_TRANSITION"));

        postJson(id + "/investigation", """
                {"investigatorId":"siu-04"}""")
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UNDER_INVESTIGATION"));

        // Rule violation: the investigator cannot approve their own finding
        postJson(id + "/outcome", """
                {"outcome":"FRAUD_CONFIRMED","investigatorId":"siu-04","approverId":"siu-04","evidence":"Report 88"}""")
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("SECOND_APPROVER_REQUIRED"));

        postJson(id + "/outcome", """
                {"outcome":"FRAUD_CONFIRMED","investigatorId":"siu-04","approverId":"siu-09","evidence":"Report 88"}""")
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("FRAUD_CONFIRMED"));
        assertThat(payments.isHeld("CLM-9002")).isTrue();
    }

    @Test
    void clearingAnInvestigationReleasesTheHold() throws Exception {
        String id = referredClaim("CLM-9003", 1000, 65);
        postJson(id + "/investigation", """
                {"investigatorId":"siu-04"}""").andExpect(status().isOk());
        postJson(id + "/outcome", """
                {"outcome":"CLEARED","investigatorId":"siu-04","evidence":"Joint account held by spouses"}""")
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CLEARED"));
        assertThat(payments.isHeld("CLM-9003")).isFalse();
    }

    @Test
    void badInputIsRejected() throws Exception {
        postJson("", claim("CLM-9004", "acct-x", "2024-03-01", "2026-12-20", 100))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("LOSS_AFTER_REPORT"));
        postJson("", "{}").andExpect(status().isBadRequest());
        mvc.perform(get("/api/fraud-screenings/99999")).andExpect(status().isNotFound());
    }

    @Test
    void seededReferralIsInTheQueue() throws Exception {
        mvc.perform(get("/api/fraud-screenings").param("status", "REFERRED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.claimNumber=='CLM-1002')].score").value(65));
    }
}
