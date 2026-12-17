package com.dke.banking.fraud_detection.service;

import com.dke.banking.fraud_detection.domain.Decision;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * The bank's risk appetite as code: rule points on top of the model score, then thresholds.
 * Weights and thresholds are illustrative; real banks tune them per product and review them regularly.
 */
@Component
public class RiskPolicy {

    public static final int REVIEW_THRESHOLD = 40;
    public static final int BLOCK_THRESHOLD = 70;
    public static final BigDecimal AMOUNT_SPIKE_FACTOR = BigDecimal.valueOf(5);
    public static final int VELOCITY_LIMIT = 3;

    /** Facts about one payment, already computed from the profile and history. */
    public record Signals(BigDecimal amount, BigDecimal averageAmount, boolean foreignCountry,
                          long recentTransactions, boolean newDevice, boolean cardBlocked, int modelScore) {
    }

    public record Assessment(int score, Decision decision, List<String> reasons) {
    }

    public Assessment assess(Signals s) {
        if (s.cardBlocked()) {
            return new Assessment(100, Decision.BLOCK, List.of("CARD_BLOCKED"));
        }
        int score = s.modelScore();
        List<String> reasons = new ArrayList<>();
        if (s.modelScore() >= 20) {
            reasons.add("MODEL_HIGH_RISK");
        }
        if (s.averageAmount().signum() > 0
                && s.amount().compareTo(s.averageAmount().multiply(AMOUNT_SPIKE_FACTOR)) > 0) {
            score += 35;
            reasons.add("AMOUNT_SPIKE");
        }
        if (s.foreignCountry()) {
            score += 25;
            reasons.add("FOREIGN_COUNTRY");
        }
        if (s.recentTransactions() >= VELOCITY_LIMIT) {
            score += 30;
            reasons.add("HIGH_VELOCITY");
        }
        if (s.newDevice()) {
            score += 15;
            reasons.add("NEW_DEVICE");
        }
        score = Math.min(score, 100);
        Decision decision = score >= BLOCK_THRESHOLD ? Decision.BLOCK
                : score >= REVIEW_THRESHOLD ? Decision.REVIEW
                : Decision.ALLOW;
        return new Assessment(score, decision, List.copyOf(reasons));
    }
}
