package com.dke.airline.irregular_operations_irops_and_rebooking.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dke.airline.irregular_operations_irops_and_rebooking.integration.NotificationGateway;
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
class IropsApiTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    NotificationGateway notifications;

    private void cancelBf210() throws Exception {
        mvc.perform(post("/api/disruptions").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"flightNumber":"BF210","type":"CANCELLATION","reason":"Aircraft technical fault"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.flightStatus").value("CANCELLED"))
                .andExpect(jsonPath("$.protectedCount").value(3))
                .andExpect(jsonPath("$.openCount").value(1))
                .andExpect(jsonPath("$.cases[0].passengerName").value("Priya Nair"))
                .andExpect(jsonPath("$.cases[0].protectedFlight").value("BF212"))
                .andExpect(jsonPath("$.cases[2].protectedFlight").value("BF214"))
                .andExpect(jsonPath("$.cases[3].status").value("OPEN"));
    }

    @Test
    void cancelProtectAndAcceptHappyPath() throws Exception {
        cancelBf210();
        mvc.perform(post("/api/rebookings/1/accept"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.ticketNumber").value("9999000000001"));
        mvc.perform(get("/api/flights/BF210/rebookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));
        assertThat(notifications.sent()).anyMatch(m -> m.startsWith("Z9LM4C: You are confirmed on BF212"));
    }

    @Test
    void protectingOutsideTheWindowIsRejectedWith422() throws Exception {
        cancelBf210();
        mvc.perform(post("/api/rebookings/4/protect").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"flightNumber":"BF216"}"""))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.violations[0]").value(startsWith("OUTSIDE_WINDOW")));
    }

    @Test
    void cancellingTwiceAndAcceptingTwiceAreConflicts() throws Exception {
        cancelBf210();
        mvc.perform(post("/api/disruptions").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"flightNumber":"BF210","type":"CANCELLATION","reason":"retry"}"""))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/rebookings/2/accept")).andExpect(status().isOk());
        mvc.perform(post("/api/rebookings/2/accept"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.violations[0]").value(startsWith("ILLEGAL_TRANSITION")));
    }

    @Test
    void shortDelayCreatesNoRebookingCases() throws Exception {
        mvc.perform(post("/api/disruptions").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"flightNumber":"BF120","type":"DELAY","delayMinutes":90,"reason":"ATC slot"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.flightStatus").value("DELAYED"))
                .andExpect(jsonPath("$.cases", hasSize(0)));
    }
}
