package com.dke.insurance.claims_fraud_detection.domain;

import java.util.Set;

/** Domain events; topic() is the Kafka topic each one would be published to, keyed by claimNumber. */
public sealed interface FraudEvent {

    String topic();

    String claimNumber();

    record ClaimScreened(String claimNumber, int claimVersion, int score, Set<Indicator> indicators)
            implements FraudEvent {
        public String topic() {
            return "fraud.claim-screened";
        }
    }

    record ClaimReferred(String claimNumber, int claimVersion, int score, Set<Indicator> indicators)
            implements FraudEvent {
        public String topic() {
            return "fraud.claim-referred";
        }
    }

    record CaseClosed(String claimNumber, ScreeningStatus outcome, String closedBy) implements FraudEvent {
        public String topic() {
            return "fraud.case-closed";
        }
    }
}
