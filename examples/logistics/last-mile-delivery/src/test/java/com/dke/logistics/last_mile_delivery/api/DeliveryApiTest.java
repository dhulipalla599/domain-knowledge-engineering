package com.dke.logistics.last_mile_delivery.api;

import com.dke.logistics.last_mile_delivery.integration.InMemoryCustomerNotifier;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class DeliveryApiTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    InMemoryCustomerNotifier notifier;

    @Test
    void driverDeliversWithPhotoAtTheDoor() throws Exception {
        String body = """
                {"driverId":"DRV-17","latitude":52.95415,"longitude":-1.15505,
                 "proofType":"PHOTO","proofReference":"pod/DLV-1001/door.jpg","receivedBy":"Priya Raman"}""";
        mvc.perform(post("/api/deliveries/DLV-1001/proof-of-delivery")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"))
                .andExpect(jsonPath("$.proofType").value("PHOTO"));

        // retry of the same proof is idempotent
        mvc.perform(post("/api/deliveries/DLV-1001/proof-of-delivery")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"));

        assertThat(notifier.sent()).containsOnlyOnce("NG4412000187: Delivered (PHOTO)");
    }

    @Test
    void scanFarFromAddressIsRejected() throws Exception {
        mvc.perform(post("/api/deliveries/DLV-1001/proof-of-delivery")
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"driverId":"DRV-17","latitude":52.96500,"longitude":-1.15500,
                                 "proofType":"PHOTO","proofReference":"pod/DLV-1001/door.jpg"}"""))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Proof of delivery rejected"));

        mvc.perform(get("/api/deliveries/DLV-1001"))
                .andExpect(jsonPath("$.status").value("OUT_FOR_DELIVERY"));
    }

    @Test
    void finalFailedAttemptReturnsToDepot() throws Exception {
        mvc.perform(post("/api/deliveries/DLV-1004/dispatch")).andExpect(status().isOk());
        mvc.perform(post("/api/deliveries/DLV-1004/failed-attempts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driverId\":\"DRV-17\",\"reason\":\"NO_ONE_HOME\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETURNED_TO_DEPOT"))
                .andExpect(jsonPath("$.attempts").value(3));
    }

    @Test
    void cannotDeliverParcelThatIsNotOnTheVan() throws Exception {
        mvc.perform(post("/api/deliveries/DLV-1005/proof-of-delivery")
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"driverId":"DRV-17","latitude":52.96210,"longitude":-1.14200,
                                 "proofType":"PHOTO","proofReference":"x"}"""))
                .andExpect(status().isConflict());
    }
}
