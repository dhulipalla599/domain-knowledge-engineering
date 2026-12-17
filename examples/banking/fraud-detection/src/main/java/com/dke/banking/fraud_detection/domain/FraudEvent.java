package com.dke.banking.fraud_detection.domain;

import java.util.List;
import java.util.UUID;

/** Domain events. Each record's TOPIC is the Apache Kafka topic it maps to in production. */
public sealed interface FraudEvent {

    record TransactionScored(String transactionId, String customerId, int riskScore, Decision decision,
                             List<String> reasons) implements FraudEvent {
        public static final String TOPIC = "fraud.transaction.scored";
    }

    record AlertRaised(UUID alertId, String transactionId, String customerId, int riskScore)
            implements FraudEvent {
        public static final String TOPIC = "fraud.alert.raised";
    }

    record AlertResolved(UUID alertId, String transactionId, String customerId, AlertStatus outcome,
                         String analyst) implements FraudEvent {
        public static final String TOPIC = "fraud.alert.resolved";
    }
}
