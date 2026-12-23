package com.dke.insurance.claims_fraud_detection.integration;

import com.dke.insurance.claims_fraud_detection.service.ClaimFacts;

/** Port to the machine-learning model that rates how unusual a claim is. */
public interface AnomalyModelClient {

    /** 0 (typical) to 100 (highly unusual). */
    int anomalyScore(ClaimFacts facts);
}
