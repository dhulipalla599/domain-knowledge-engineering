package com.dke.retail.loyalty_program.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dke.retail.loyalty_program.integration.LoyaltyEventListeners;
import com.dke.retail.loyalty_program.integration.StubMemberNotifier;
import com.jayway.jsonpath.JsonPath;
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
class LoyaltyApiTest {

    @Autowired MockMvc mvc;
    @Autowired LoyaltyEventListeners listeners;
    @Autowired StubMemberNotifier notifier;

    @Test
    void earnRedeemAndConfirmHappyPath() throws Exception {
        String earn = "{\"orderId\":\"ORD-60001\",\"eligibleAmount\":84.99}";
        mvc.perform(post("/api/members/M-1001/earn").contentType(MediaType.APPLICATION_JSON).content(earn))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pointsEarned", is(126)))
                .andExpect(jsonPath("$.balanceAfter", is(2526)));

        // the POS retries the same order: no double credit
        mvc.perform(post("/api/members/M-1001/earn").contentType(MediaType.APPLICATION_JSON).content(earn))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pointsEarned", is(126)))
                .andExpect(jsonPath("$.balanceAfter", is(2526)));

        String body = mvc.perform(post("/api/members/M-1001/redemptions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":\"ORD-60002\",\"points\":1500}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.redemption.status", is("RESERVED")))
                .andExpect(jsonPath("$.redemption.discountValue", is(15.00)))
                .andExpect(jsonPath("$.balanceAfter", is(1026)))
                .andReturn().getResponse().getContentAsString();
        String redemptionId = JsonPath.read(body, "$.redemption.id");

        mvc.perform(post("/api/redemptions/" + redemptionId + "/confirm"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CONFIRMED")));
        mvc.perform(post("/api/redemptions/" + redemptionId + "/release"))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/members/M-1001")).andExpect(jsonPath("$.pointsBalance", is(1026)));

        assertThat(listeners.publishedTopics()).containsExactly(
                "loyalty.points-earned", "loyalty.points-reserved", "loyalty.redemption-confirmed");
        assertThat(notifier.sent()).hasSize(2);
    }

    @Test
    void releaseReturnsHeldPoints() throws Exception {
        String body = mvc.perform(post("/api/members/M-1001/redemptions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":\"ORD-60003\",\"points\":500}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String redemptionId = JsonPath.read(body, "$.redemption.id");
        mvc.perform(post("/api/redemptions/" + redemptionId + "/release"))
                .andExpect(jsonPath("$.status", is("RELEASED")));
        mvc.perform(get("/api/members/M-1001")).andExpect(jsonPath("$.pointsBalance", is(2400)));
    }

    @Test
    void redemptionRulesAreEnforced() throws Exception {
        mvc.perform(post("/api/members/M-1002/redemptions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":\"ORD-60010\",\"points\":550}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail",
                        is("Redemptions must be at least 500 points in blocks of 100, was 550")));

        mvc.perform(post("/api/members/M-1002/redemptions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":\"ORD-60010\",\"points\":500}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail", is("Member M-1002 has 300 points, cannot redeem 500")));

        mvc.perform(post("/api/members/M-1003/redemptions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":\"ORD-60011\",\"points\":1000}"))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/members/M-9999/earn").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":\"ORD-60012\",\"eligibleAmount\":10}"))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/members/M-1001/earn").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":\"\",\"eligibleAmount\":-1}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/members/M-1002")).andExpect(jsonPath("$.pointsBalance", is(300)));
    }
}
