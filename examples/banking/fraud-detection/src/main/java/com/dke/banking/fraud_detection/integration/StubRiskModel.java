package com.dke.banking.fraud_detection.integration;

import com.dke.banking.fraud_detection.domain.TransactionDetails;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Deterministic stand-in for a hosted model (for example a gradient-boosted model behind an
 * inference endpoint). Scores merchant categories that are popular with fraudsters higher.
 */
@Component
public class StubRiskModel implements RiskModel {

    /** 4829 money transfer, 6051 quasi-cash / crypto, 7995 gambling. */
    private static final Set<String> HIGH_RISK_MCC = Set.of("4829", "6051", "7995");

    @Override
    public int score(TransactionDetails tx) {
        return HIGH_RISK_MCC.contains(tx.mcc()) ? 20 : 5;
    }
}
