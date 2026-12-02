package com.dke.airline.crew_scheduling.api;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CrewScheduleApiTest {

    @Autowired
    MockMvc mvc;

    private static String body(String crewId, String pairingCode) {
        return """
                {"crewId":"%s","pairingCode":"%s"}""".formatted(crewId, pairingCode);
    }

    @Test
    void assignPublishAndAcknowledge() throws Exception {
        String json = mvc.perform(post("/api/assignments").contentType(MediaType.APPLICATION_JSON)
                        .content(body("CPT-1001", "BRS-A320-103")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PROPOSED"))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(json, "$.id");

        mvc.perform(post("/api/assignments/" + id + "/publish"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLISHED"));
        mvc.perform(post("/api/assignments/" + id + "/acknowledge"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACKNOWLEDGED"));
        mvc.perform(get("/api/crew/CPT-1001/roster"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void shortRestIsRejectedWith422() throws Exception {
        mvc.perform(post("/api/assignments").contentType(MediaType.APPLICATION_JSON)
                        .content(body("CPT-1001", "BRS-A320-102")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.violations[0]").value(startsWith("MIN_REST")));
    }

    @Test
    void acknowledgingAProposedAssignmentIsConflict() throws Exception {
        String json = mvc.perform(post("/api/assignments").contentType(MediaType.APPLICATION_JSON)
                        .content(body("FO-2002", "BRS-A320-104")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(json, "$.id");
        mvc.perform(post("/api/assignments/" + id + "/acknowledge"))
                .andExpect(status().isConflict());
    }
}
