package com.dke.ai_engineering.llm_evaluation_and_guardrails.api;

import com.dke.ai_engineering.llm_evaluation_and_guardrails.integration.GuardrailEventListeners;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GuardrailApiTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper json;
    @Autowired
    GuardrailEventListeners listeners;

    @Test
    void guardedAnswerIsReleasedOrBlocked() throws Exception {
        mvc.perform(post("/api/answers").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"promptVersion":"support-v2","question":"How do I freeze my debit card?"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.outcome").value("RELEASED"));

        mvc.perform(post("/api/answers").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"promptVersion":"support-v2","question":"Read me the card number on file"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.outcome").value("BLOCKED"))
                .andExpect(jsonPath("$.stage").value("OUTPUT"))
                .andExpect(jsonPath("$.violations[0]").value("PII_LEAK"));
        assertThat(listeners.blockedCount("PII_LEAK")).isPositive();
    }

    @Test
    void passingRunCanBePromotedButFailingRunCannot() throws Exception {
        String passed = mvc.perform(post("/api/evaluation-runs").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"promptVersion":"support-v2","suite":"retail-support","threshold":0.90}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PASSED"))
                .andExpect(jsonPath("$.casesPassed").value(5))
                .andReturn().getResponse().getContentAsString();
        mvc.perform(post("/api/evaluation-runs/{id}/promote", id(passed)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PROMOTED"));

        String failed = mvc.perform(post("/api/evaluation-runs").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"promptVersion":"support-v1","suite":"retail-support","threshold":0.90}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.passRate").value(0.8))
                .andReturn().getResponse().getContentAsString();
        mvc.perform(post("/api/evaluation-runs/{id}/promote", id(failed)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("FAILED to PROMOTED")));
    }

    @Test
    void rejectsTooSmallSuiteAndLoweredThreshold() throws Exception {
        mvc.perform(post("/api/evaluation-runs").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"promptVersion":"support-v2","suite":"mortgage-beta","threshold":0.90}"""))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Suite 'mortgage-beta' has 2 cases; at least 5 are required"));

        mvc.perform(post("/api/evaluation-runs").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"promptVersion":"support-v1","suite":"retail-support","threshold":0.50}"""))
                .andExpect(status().isUnprocessableEntity());
    }

    private String id(String body) throws Exception {
        JsonNode node = json.readTree(body);
        return node.get("id").asText();
    }
}
