package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.ZoneOffset;
import org.hamcrest.Matchers;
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
class ClaimApiTest {

    @Autowired
    MockMvc mvc;

    private static final String REMIT_BALANCED = """
            {"traceNumber":"EFT-1001","paidAmount":143.00,"adjustments":[
              {"groupCode":"CO","reasonCode":"45","amount":52.00},
              {"groupCode":"PR","reasonCode":"3","amount":30.00}]}""";

    @Test
    void createSubmitAndPayAClaim() throws Exception {
        String create = """
                {"encounterId":"enc-9001","patientName":"Lena Park","memberId":"BPH555000111","payerId":"bluepine",
                 "billingProviderNpi":"1234567893","serviceDate":"%s","diagnosisCodes":["J02.9"],
                 "lines":[{"procedureCode":"99213","units":1,"chargeAmount":180.00,"diagnosisPointer":1},
                          {"procedureCode":"87880","units":1,"chargeAmount":45.00,"diagnosisPointer":1}]}"""
                .formatted(LocalDate.now(ZoneOffset.UTC).minusDays(3));
        String json = mvc.perform(post("/api/claims").contentType(MediaType.APPLICATION_JSON).content(create))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.totalCharge").value(225.00))
                .andReturn().getResponse().getContentAsString();
        String id = json.replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");

        mvc.perform(post("/api/claims").contentType(MediaType.APPLICATION_JSON).content(create))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/claims/" + id + "/submit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.payerClaimControlNumber").value(Matchers.startsWith("PCN-")));

        mvc.perform(post("/api/claims/" + id + "/remittances").contentType(MediaType.APPLICATION_JSON).content(REMIT_BALANCED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.paidAmount").value(143.00))
                .andExpect(jsonPath("$.patientResponsibility").value(30.00));

        // a re-delivered 835 with the same trace number does not double-post
        mvc.perform(post("/api/claims/" + id + "/remittances").contentType(MediaType.APPLICATION_JSON).content(REMIT_BALANCED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paidAmount").value(143.00));
    }

    @Test
    void rejectsClaimPastTimelyFiling() throws Exception {
        mvc.perform(post("/api/claims/clm-1002/submit"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value(Matchers.containsString("timely filing limit of 90 days")));
        mvc.perform(get("/api/claims/clm-1002"))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void rejectsUnbalancedRemittance() throws Exception {
        mvc.perform(post("/api/claims/clm-1003/remittances").contentType(MediaType.APPLICATION_JSON).content("""
                        {"traceNumber":"EFT-2002","paidAmount":150.00,"adjustments":[
                          {"groupCode":"CO","reasonCode":"45","amount":60.00},
                          {"groupCode":"PR","reasonCode":"2","amount":38.00}]}"""))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value(Matchers.containsString("does not balance")));
    }

    @Test
    void clearinghouseRejectionAndIllegalTransition() throws Exception {
        mvc.perform(post("/api/claims/clm-1004/submit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.rejectionReason").value(Matchers.containsString("member not found")));
        mvc.perform(post("/api/claims/clm-1001/remittances").contentType(MediaType.APPLICATION_JSON).content(REMIT_BALANCED))
                .andExpect(status().isConflict());
    }
}
