package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.Claim;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.Payer;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ClaimScrubberTest {

    private final ClaimScrubber scrubber = new ClaimScrubber();
    private final Payer payer = new Payer("bluepine", "Bluepine Health Plan", 90);
    private final LocalDate today = LocalDate.of(2026, 12, 4);

    private Claim claim(LocalDate serviceDate, int pointer) {
        Claim c = new Claim("enc-1", "Maya Okafor", "BPH1", "bluepine", "1234567893", serviceDate, List.of("J02.9"));
        c.addLine("99213", 1, new BigDecimal("180.00"), pointer);
        return c;
    }

    @Test
    void cleanClaimPasses() {
        assertThat(scrubber.scrub(claim(today.minusDays(10), 1), payer, today)).isEmpty();
    }

    @Test
    void lastDayOfTimelyFilingIsStillAllowed() {
        assertThat(scrubber.scrub(claim(today.minusDays(90), 1), payer, today)).isEmpty();
    }

    @Test
    void rejectsClaimPastTimelyFilingLimit() {
        assertThat(scrubber.scrub(claim(today.minusDays(91), 1), payer, today))
                .singleElement().asString().contains("timely filing limit of 90 days");
    }

    @Test
    void rejectsDiagnosisPointerOutsideTheClaim() {
        assertThat(scrubber.scrub(claim(today.minusDays(1), 2), payer, today))
                .singleElement().asString().contains("line 1 points to diagnosis 2");
    }

    @Test
    void rejectsFutureServiceDate() {
        assertThat(scrubber.scrub(claim(today.plusDays(1), 1), payer, today))
                .singleElement().asString().contains("in the future");
    }
}
