package com.dke.healthcare.prior_authorization.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dke.healthcare.prior_authorization.domain.AuthStatus;
import com.dke.healthcare.prior_authorization.integration.InMemoryProviderNotificationGateway;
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
class PriorAuthApiTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    InMemoryProviderNotificationGateway notifications;

    private static String body(String member, String service, String dx, int units) {
        return """
                {"memberId":"%s","providerNpi":"1234567893","serviceCode":"%s","diagnosisCode":"%s",
                 "units":%d,"serviceDate":"2027-01-10","urgency":"STANDARD"}""".formatted(member, service, dx, units);
    }

    @Test
    void submitAutoApprovesAndRetryWithSameKeyReturnsSameRequest() throws Exception {
        mvc.perform(post("/api/prior-auths").header("Idempotency-Key", "ehr-abc-1")
                        .contentType(MediaType.APPLICATION_JSON).content(body("M-1001", "70551", "G43.909", 1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.authorizationNumber").isNotEmpty())
                .andExpect(jsonPath("$.decidedBy").value("auto-adjudication"));

        mvc.perform(post("/api/prior-auths").header("Idempotency-Key", "ehr-abc-1")
                        .contentType(MediaType.APPLICATION_JSON).content(body("M-1001", "70551", "G43.909", 1)))
                .andExpect(status().isOk());

        assertThat(notifications.sent()).hasSize(1);
        assertThat(notifications.sent().get(0).status()).isEqualTo(AuthStatus.APPROVED);
    }

    @Test
    void pendedRequestIsDecidedByClinicalReviewer() throws Exception {
        mvc.perform(get("/api/prior-auths").param("status", "PENDED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("33333333-3333-4333-8333-333333333333")); // expedited first

        mvc.perform(post("/api/prior-auths/22222222-2222-4222-8222-222222222222/decision")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"outcome\":\"DENIED\",\"reviewerId\":\"dr-okafor\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("DENIAL_REASON_REQUIRED"));

        mvc.perform(post("/api/prior-auths/22222222-2222-4222-8222-222222222222/decision")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"outcome\":\"APPROVED\",\"reviewerId\":\"dr-okafor\",\"reason\":\"Red flags documented\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mvc.perform(post("/api/prior-auths/22222222-2222-4222-8222-222222222222/decision")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"outcome\":\"DENIED\",\"reviewerId\":\"dr-okafor\",\"reason\":\"Changed mind\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ILLEGAL_TRANSITION"));
    }

    @Test
    void rejectsIneligibleMemberAndServicesThatNeedNoAuth() throws Exception {
        mvc.perform(post("/api/prior-auths").header("Idempotency-Key", "ehr-abc-2")
                        .contentType(MediaType.APPLICATION_JSON).content(body("M-2002", "70551", "G43.909", 1)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("MEMBER_NOT_ELIGIBLE"));

        mvc.perform(post("/api/prior-auths").header("Idempotency-Key", "ehr-abc-3")
                        .contentType(MediaType.APPLICATION_JSON).content(body("M-1001", "99213", "J06.9", 1)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("AUTH_NOT_REQUIRED"));

        mvc.perform(post("/api/prior-auths")
                        .contentType(MediaType.APPLICATION_JSON).content(body("M-1001", "70551", "G43.909", 1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MISSING_HEADER"));
    }
}
