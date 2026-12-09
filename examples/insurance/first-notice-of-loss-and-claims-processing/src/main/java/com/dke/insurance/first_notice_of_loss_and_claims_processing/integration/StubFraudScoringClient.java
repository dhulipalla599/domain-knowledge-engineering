package com.dke.insurance.first_notice_of_loss_and_claims_processing.integration;

import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.Claim;
import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.Policy;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;

/** Deterministic rule-based stand-in for a fraud model, using two classic red flags. */
@Component
public class StubFraudScoringClient implements FraudScoringClient {

    @Override
    public int score(Policy policy, Claim claim) {
        int score = 10;
        if (ChronoUnit.DAYS.between(policy.getEffectiveFrom(), claim.getLossDate()) < 30) {
            score += 40; // loss soon after inception
        }
        if (claim.getReserveAmount().compareTo(policy.getCoverageLimit().multiply(new BigDecimal("0.8"))) > 0) {
            score += 40; // estimate close to the limit
        }
        return score;
    }
}
