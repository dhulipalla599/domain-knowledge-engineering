package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain;

import java.math.BigDecimal;

/** Domain events. Each record is named after the Kafka topic it would be published to in production. */
public final class ClaimEvents {

    private ClaimEvents() {
    }

    /** Topic: rcm.claim-submitted */
    public record ClaimSubmitted(String claimId, String payerId, BigDecimal totalCharge) {
    }

    /** Topic: rcm.claim-acknowledged (clearinghouse/payer 277CA acceptance or rejection) */
    public record ClaimAcknowledged(String claimId, boolean accepted, String payerClaimControlNumber, String rejectionReason) {
    }

    /** Topic: rcm.remittance-posted (835 payment posted against the claim) */
    public record RemittancePosted(String claimId, String traceNumber, BigDecimal paidAmount, BigDecimal patientResponsibility) {
    }
}
