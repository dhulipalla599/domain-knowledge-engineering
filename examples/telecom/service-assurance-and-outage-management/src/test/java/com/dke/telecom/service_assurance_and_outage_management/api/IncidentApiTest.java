package com.dke.telecom.service_assurance_and_outage_management.api;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.dke.telecom.service_assurance_and_outage_management.integration.InMemoryNotificationGateway;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(IncidentApiTest.FixedClock.class)
class IncidentApiTest {

    /** "Now" is 2026-12-15T14:00:00Z. */
    @TestConfiguration
    static class FixedClock {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2026-12-15T14:00:00Z"), ZoneOffset.UTC);
        }
    }

    @Autowired MockMvc mvc;
    @Autowired InMemoryNotificationGateway notifications;

    private String alarm(String id, String site, String severity, String raisedAt) {
        return """
            {"sourceAlarmId":"%s","siteId":"%s","alarmType":"CELL_UNAVAILABLE","severity":"%s","raisedAt":"%s"}
            """.formatted(id, site, severity, raisedAt);
    }

    @Test
    void alarmsCorrelateIntoOneIncidentWhichIsRestoredAndClosed() throws Exception {
        String id = mvc.perform(post("/api/alarms").contentType(MediaType.APPLICATION_JSON)
                        .content(alarm("EMS-T-1", "SITE-NW-0142", "CRITICAL", "2026-12-15T13:58:00Z")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.correlation").value("NEW_INCIDENT"))
                .andExpect(jsonPath("$.priority").value("P1"))
                .andReturn().getResponse().getContentAsString().replaceAll(".*\"incidentId\":(\\d+).*", "$1");

        mvc.perform(post("/api/alarms").contentType(MediaType.APPLICATION_JSON)
                        .content(alarm("EMS-T-2", "SITE-NW-0142", "MAJOR", "2026-12-15T13:58:20Z")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.correlation").value("CORRELATED"))
                .andExpect(jsonPath("$.alarmCount").value(2));

        mvc.perform(post("/api/alarms").contentType(MediaType.APPLICATION_JSON)
                        .content(alarm("EMS-T-2", "SITE-NW-0142", "MAJOR", "2026-12-15T13:58:20Z")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correlation").value("DUPLICATE"))
                .andExpect(jsonPath("$.alarmCount").value(2));

        mvc.perform(post("/api/incidents/" + id + "/acknowledge").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"assignee\":\"noc-tier2\"}"))
                .andExpect(jsonPath("$.status").value("ACKNOWLEDGED"));

        mvc.perform(post("/api/incidents/" + id + "/restore").contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("ROOT_CAUSE_REQUIRED"));

        mvc.perform(post("/api/incidents/" + id + "/restore").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rootCauseCode\":\"POWER_MAINS_FAILURE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESTORED"));

        mvc.perform(post("/api/incidents/" + id + "/close"))
                .andExpect(jsonPath("$.status").value("CLOSED"));

        assertTrue(notifications.sent().stream().anyMatch(s -> s.startsWith("PAGE incident=" + id)));
        assertTrue(notifications.sent().stream().anyMatch(s -> s.contains("restored")));
    }

    @Test
    void futureAlarmIsRejectedAndOpenIncidentCannotBeClosed() throws Exception {
        mvc.perform(post("/api/alarms").contentType(MediaType.APPLICATION_JSON)
                        .content(alarm("EMS-T-9", "SITE-NW-0077", "MAJOR", "2026-12-15T15:00:00Z")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("INVALID_EVENT_TIME"));

        mvc.perform(post("/api/incidents/1/close"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("ILLEGAL_STATE_TRANSITION"));
    }
}
