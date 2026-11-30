package com.dke.logistics.package_tracking_and_visibility.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dke.logistics.package_tracking_and_visibility.integration.InMemoryCustomerNotifier;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class TrackingApiTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    InMemoryCustomerNotifier notifier;

    private ResultActions scan(String eventId, String tn, String type, String at) throws Exception {
        String body = """
                {"eventId":"%s","trackingNumber":"%s","scanType":"%s","location":"Leeds delivery unit","occurredAt":"%s"}
                """.formatted(eventId, tn, type, at);
        return mvc.perform(post("/api/scans").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void outForDeliveryScanIsAppliedOnceAndNotifiesCustomer() throws Exception {
        for (int i = 0; i < 2; i++) {
            scan("EV-T1", "KP1000000001", "OUT_FOR_DELIVERY", "2026-11-29T08:00:00Z")
                    .andExpect(status().is(i == 0 ? 201 : 200))
                    .andExpect(jsonPath("$.outcome").value(i == 0 ? "APPLIED" : "DUPLICATE"))
                    .andExpect(jsonPath("$.status").value("OUT_FOR_DELIVERY"));
        }
        mvc.perform(get("/api/parcels/KP1000000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OUT_FOR_DELIVERY"))
                .andExpect(jsonPath("$.timeline.length()").value(4));
        assertThat(notifier.sent()).filteredOn(m -> m.startsWith("KP1000000001")).hasSize(1);
    }

    @Test
    void lateArrivingScanJoinsHistoryWithoutChangingStatus() throws Exception {
        scan("EV-T2", "KP1000000002", "ARRIVED_AT_HUB", "2026-11-26T02:00:00Z")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("LATE_ARRIVAL"))
                .andExpect(jsonPath("$.status").value("OUT_FOR_DELIVERY"));
    }

    @Test
    void scanAfterDeliveryIsRejectedWith409() throws Exception {
        scan("EV-T3", "KP1000000003", "OUT_FOR_DELIVERY", "2026-11-29T08:00:00Z")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Parcel KP1000000003 cannot move from DELIVERED to OUT_FOR_DELIVERY"));
    }

    @Test
    void futureDatedScanIsRejectedWith422() throws Exception {
        scan("EV-T4", "KP1000000004", "PICKED_UP", "2099-01-01T00:00:00Z")
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail", startsWith("Scan EV-T4 is dated")));
    }

    @Test
    void unknownTrackingNumberIsRejectedWith404() throws Exception {
        mvc.perform(get("/api/parcels/KP9999999999")).andExpect(status().isNotFound());
    }
}
