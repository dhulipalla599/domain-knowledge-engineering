package com.dke.banking.loan_origination.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class LoanApplicationApiTest {

    @Autowired
    MockMvc mvc;

    private ResultActions submit(String key, String applicantId, String amount, int term, boolean consent)
            throws Exception {
        return mvc.perform(post("/api/applications").header("Idempotency-Key", key)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"applicantId":"%s","amount":%s,"termMonths":%d,"creditCheckConsent":%s}"""
                        .formatted(applicantId, amount, term, consent)));
    }

    @Test
    void submitApproveAcceptAndFund() throws Exception {
        String json = submit("key-1", "APP-1002", "15000.00", 48, true)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.apr").value(10.99))
                .andExpect(jsonPath("$.monthlyPayment").value(387.61))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(json, "$.id");

        mvc.perform(post("/api/applications/" + id + "/accept"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
        mvc.perform(post("/api/applications/" + id + "/fund"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FUNDED"))
                .andExpect(jsonPath("$.disbursementReference").exists());
    }

    @Test
    void replayingTheIdempotencyKeyReturnsTheSameApplication() throws Exception {
        String first = submit("key-2", "APP-1002", "15000.00", 48, true).andReturn().getResponse().getContentAsString();
        submit("key-2", "APP-1002", "15000.00", 48, true)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value((String) JsonPath.read(first, "$.id")));
    }

    @Test
    void secondOpenApplicationIsRejectedWith409() throws Exception {
        submit("key-3", "APP-1003", "8000.00", 36, true)
                .andExpect(jsonPath("$.status").value("REFERRED"));
        submit("key-4", "APP-1003", "5000.00", 24, true)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_APPLICATION"));
    }

    @Test
    void missingCreditConsentIsRejectedWith422() throws Exception {
        submit("key-5", "APP-1002", "15000.00", 48, false)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("CONSENT_REQUIRED"));
    }

    @Test
    void fundingBeforeAcceptanceIsRejectedWith409() throws Exception {
        String json = submit("key-6", "APP-1002", "15000.00", 48, true).andReturn().getResponse().getContentAsString();
        mvc.perform(post("/api/applications/" + JsonPath.read(json, "$.id") + "/fund"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ILLEGAL_STATE"));
    }
}
