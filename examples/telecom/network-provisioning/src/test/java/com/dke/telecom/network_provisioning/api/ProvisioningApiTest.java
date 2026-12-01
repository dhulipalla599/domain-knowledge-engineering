package com.dke.telecom.network_provisioning.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dke.telecom.network_provisioning.integration.ProvisioningEventListener;
import com.dke.telecom.network_provisioning.repository.AccessPortRepository;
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
@DirtiesContext
class ProvisioningApiTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ProvisioningEventListener listener;
    @Autowired
    AccessPortRepository ports;

    private ResultActions submit(String ext, String account, String exchange, int mbps) throws Exception {
        String body = """
                {"externalOrderId":"%s","accountId":"%s","exchangeCode":"%s","bandwidthMbps":%d}
                """.formatted(ext, account, exchange, mbps);
        return mvc.perform(post("/api/provisioning-orders").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void newOrderIsActivatedOnceAndReplayIsIdempotent() throws Exception {
        String json = submit("CRM-T1", "ACC-9001", "LDS", 500)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.portId").value("LDS-OLT1-P02"))
                .andExpect(jsonPath("$.vlanId").value(102))
                .andReturn().getResponse().getContentAsString();
        String orderId = JsonPath.read(json, "$.orderId");

        submit("CRM-T1", "ACC-9001", "LDS", 500)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(orderId));
        mvc.perform(get("/api/provisioning-orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
        assertThat(listener.received()).containsOnlyOnce("provisioning.service-activated:" + orderId);

        submit("CRM-T1", "ACC-9001", "LDS", 900)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("External order CRM-T1 was already used with different details"));
    }

    @Test
    void fullExchangeIsRejectedWith409() throws Exception {
        submit("CRM-T2", "ACC-9002", "YRK", 100)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No free port in exchange YRK supports 100 Mbps"));
    }

    @Test
    void exchangeOutsideFootprintIsRejectedWith422() throws Exception {
        submit("CRM-T3", "ACC-9003", "MAN", 100)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Exchange MAN is not in the network footprint"));
    }

    @Test
    void activationFailureReleasesThePort() throws Exception {
        submit("CRM-T4", "ACC-9004", "BRS", 300)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.failureReason", startsWith("Access node did not confirm")));
        assertThat(ports.findById("BRS-OLT1-P01").orElseThrow().isFree()).isTrue();
    }

    @Test
    void activeServiceCannotBeCancelled() throws Exception {
        mvc.perform(post("/api/provisioning-orders/PO-SEED0001/cancel"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Order PO-SEED0001 cannot move from ACTIVE to CANCELLED"));
    }
}
