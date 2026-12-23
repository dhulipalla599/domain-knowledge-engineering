package com.dke.insurance.claims_fraud_detection.service;

import java.math.BigDecimal;
import java.time.LocalDate;

/** What the claims system knew about a claim at one version of it. */
public record ClaimFacts(
        String claimNumber,
        int claimVersion,
        String claimantId,
        String payoutAccountToken,
        LocalDate policyInception,
        LocalDate lossDate,
        LocalDate reportedOn,
        BigDecimal claimedAmount,
        BigDecimal insuredValue,
        int claimsLast12Months) {
}
