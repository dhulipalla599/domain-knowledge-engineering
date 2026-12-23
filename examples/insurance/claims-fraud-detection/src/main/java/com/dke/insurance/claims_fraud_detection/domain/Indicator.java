package com.dke.insurance.claims_fraud_detection.domain;

/** Red flags the scorer can raise. Points are illustrative; real weights are calibrated on investigated claims. */
public enum Indicator {
    EARLY_LOSS(25, "Loss within 30 days of policy inception"),
    LATE_REPORT(10, "Reported more than 14 days after the loss"),
    FREQUENT_CLAIMS(15, "Three or more claims in the last 12 months"),
    SHARED_PAYOUT_ACCOUNT(40, "Payout account already used by a different claimant"),
    MODEL_ANOMALY(20, "Anomaly model rates the claim as unusual");

    private final int points;
    private final String description;

    Indicator(int points, String description) {
        this.points = points;
        this.description = description;
    }

    public int points() {
        return points;
    }

    public String description() {
        return description;
    }
}
