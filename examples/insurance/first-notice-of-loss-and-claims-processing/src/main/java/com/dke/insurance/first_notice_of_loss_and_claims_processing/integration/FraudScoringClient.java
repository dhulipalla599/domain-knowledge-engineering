package com.dke.insurance.first_notice_of_loss_and_claims_processing.integration;

import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.Claim;
import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.Policy;

/** Scores a new claim 0-100 for fraud indicators. Production: a vendor or in-house model endpoint. */
public interface FraudScoringClient {

    int score(Policy policy, Claim claim);
}
