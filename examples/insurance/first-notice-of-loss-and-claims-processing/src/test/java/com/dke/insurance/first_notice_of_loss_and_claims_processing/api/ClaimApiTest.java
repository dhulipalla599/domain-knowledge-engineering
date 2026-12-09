package com.dke.insurance.first_notice_of_loss_and_claims_processing.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.ClaimEvent;
import com.dke.insurance.first_notice_of_loss_and_claims_processing.integration.ClaimEventListener;
import java.time.LocalDate;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class ClaimApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ClaimEventListener listener;

    private ResultActions report(String key, String policy, LocalDate lossDate, String peril, int estimate)
            throws Exception {
        String body = """
                {"policyNumber":"%s","lossDate":"%s","peril":"%s","description":"test","estimatedLoss":%d}"""
                .formatted(policy, lossDate, peril, estimate);
        return mvc.perform(post("/api/claims").header("Idempotency-Key", key)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void fnolToPaymentHappyPathWithIdempotentReplayAndDuplicateGuard() throws Exception {
        LocalDate lossDate = LocalDate.now().minusDays(3);
        String body = report("t-water", "HO-1001", lossDate, "WATER_ESCAPE", 12000)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("COVERAGE_CONFIRMED"))
                .andExpect(jsonPath("$.reserveAmount").value(12000))
                .andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"id\":(\\d+).*", "$1");

        report("t-water", "HO-1001", lossDate, "WATER_ESCAPE", 12000)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(Integer.parseInt(id)));
        report("t-water-again", "HO-1001", lossDate, "WATER_ESCAPE", 12000)
                .andExpect(status().isConflict());

        String settle = "{\"adjusterId\":\"adj-07\",\"assessedLoss\":11000}";
        mvc.perform(post("/api/claims/" + id + "/settlement").contentType(MediaType.APPLICATION_JSON).content(settle))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.paidAmount").value(10000))
                .andExpect(jsonPath("$.paymentReference").value("PAY-CLM-%06d".formatted(Long.parseLong(id))));
        mvc.perform(post("/api/claims/" + id + "/settlement").contentType(MediaType.APPLICATION_JSON).content(settle))
                .andExpect(status().isConflict());

        Assertions.assertThat(listener.published()).anyMatch(e -> e instanceof ClaimEvent.PaymentIssued);
    }

    @Test
    void uncoveredPerilIsRecordedAndDenied() throws Exception {
        report("t-flood", "HO-1001", LocalDate.now().minusDays(1), "FLOOD", 30000)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DENIED"))
                .andExpect(jsonPath("$.statusReason").value("Peril FLOOD is not covered by the policy"));
    }

    @Test
    void lateNoticeIsReferredToSiu() throws Exception {
        report("t-late", "HO-1001", LocalDate.now().minusDays(45), "STORM", 8000)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REFERRED_TO_SIU"))
                .andExpect(jsonPath("$.statusReason").value("Late notice of loss"));
    }

    @Test
    void lossBelowDeductibleCannotBeSettled() throws Exception {
        String body = report("t-glass", "MO-2002", LocalDate.now().minusDays(2), "GLASS", 400)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"id\":(\\d+).*", "$1");
        mvc.perform(post("/api/claims/" + id + "/settlement").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"adjusterId\":\"adj-07\",\"assessedLoss\":400}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void futureLossDateIsRejected() throws Exception {
        report("t-future", "HO-1001", LocalDate.now().plusDays(2), "FIRE", 1000)
                .andExpect(status().isBadRequest());
    }

    @Test
    void seededSiuQueueIsVisible() throws Exception {
        mvc.perform(get("/api/claims").param("status", "REFERRED_TO_SIU"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].policyNumber").value("HO-1003"));
    }
}
