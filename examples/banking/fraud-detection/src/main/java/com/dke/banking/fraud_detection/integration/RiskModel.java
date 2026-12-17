package com.dke.banking.fraud_detection.integration;

import com.dke.banking.fraud_detection.domain.TransactionDetails;

/** Port to the machine-learning model that returns a 0-100 risk score. */
public interface RiskModel {

    int score(TransactionDetails tx);
}
