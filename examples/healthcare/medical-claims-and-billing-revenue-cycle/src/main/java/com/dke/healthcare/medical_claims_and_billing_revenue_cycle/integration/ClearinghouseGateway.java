package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.integration;

import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.Claim;

/** Sends a claim (an X12 837P in production) and returns the front-end acknowledgement (999/277CA). */
public interface ClearinghouseGateway {

    Acknowledgement submit(Claim claim);

    record Acknowledgement(boolean accepted, String payerClaimControlNumber, String rejectionReason) {
    }
}
