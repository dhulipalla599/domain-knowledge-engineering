package com.dke.insurance.claims_fraud_detection.service;

import static java.time.temporal.ChronoUnit.DAYS;

import com.dke.insurance.claims_fraud_detection.domain.Indicator;
import com.dke.insurance.claims_fraud_detection.integration.AnomalyModelClient;
import com.dke.insurance.claims_fraud_detection.repository.FraudScreeningRepository;
import java.util.EnumSet;
import java.util.Set;
import org.springframework.stereotype.Component;

/** Turns claim facts into indicators and a 0-100 score. Every point is explained by an indicator. */
@Component
public class FraudScorer {

    static final int EARLY_LOSS_DAYS = 30;
    static final int LATE_REPORT_DAYS = 14;
    static final int FREQUENT_CLAIMS = 3;
    static final int MODEL_CUTOFF = 80;

    private final FraudScreeningRepository screenings;
    private final AnomalyModelClient model;

    public FraudScorer(FraudScreeningRepository screenings, AnomalyModelClient model) {
        this.screenings = screenings;
        this.model = model;
    }

    public record Assessment(int score, Set<Indicator> indicators) {
    }

    public Assessment assess(ClaimFacts facts) {
        Set<Indicator> found = EnumSet.noneOf(Indicator.class);
        if (DAYS.between(facts.policyInception(), facts.lossDate()) < EARLY_LOSS_DAYS) {
            found.add(Indicator.EARLY_LOSS);
        }
        if (DAYS.between(facts.lossDate(), facts.reportedOn()) > LATE_REPORT_DAYS) {
            found.add(Indicator.LATE_REPORT);
        }
        if (facts.claimsLast12Months() >= FREQUENT_CLAIMS) {
            found.add(Indicator.FREQUENT_CLAIMS);
        }
        if (screenings.existsByPayoutAccountTokenAndClaimantIdNot(facts.payoutAccountToken(), facts.claimantId())) {
            found.add(Indicator.SHARED_PAYOUT_ACCOUNT);
        }
        if (model.anomalyScore(facts) >= MODEL_CUTOFF) {
            found.add(Indicator.MODEL_ANOMALY);
        }
        int score = Math.min(100, found.stream().mapToInt(Indicator::points).sum());
        return new Assessment(score, found);
    }
}
