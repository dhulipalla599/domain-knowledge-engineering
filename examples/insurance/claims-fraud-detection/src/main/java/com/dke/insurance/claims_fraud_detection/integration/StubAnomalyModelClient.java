package com.dke.insurance.claims_fraud_detection.integration;

import com.dke.insurance.claims_fraud_detection.service.ClaimFacts;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

/** Deterministic stand-in: the closer the claim is to the full insured value, the more unusual it looks. */
@Component
public class StubAnomalyModelClient implements AnomalyModelClient {

    @Override
    public int anomalyScore(ClaimFacts facts) {
        return facts.claimedAmount().multiply(BigDecimal.valueOf(100))
                .divide(facts.insuredValue(), 0, RoundingMode.HALF_UP)
                .min(BigDecimal.valueOf(100))
                .intValue();
    }
}
